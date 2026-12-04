package com.ayoub.vidora.services;


import com.ayoub.vidora.dtos.DownloadRequest;
import com.ayoub.vidora.enums.DownloadStatus;
import com.ayoub.vidora.enums.OutputFormat;
import com.ayoub.vidora.models.DownloadItem;
import com.ayoub.vidora.utils.BinaryLocator;
import com.ayoub.vidora.utils.ProcessRunner;
import javafx.application.Platform;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.Consumer;

/**
 * Runs one yt-dlp download, reports progress to its {@link DownloadItem} and
 * supports cancellation.
 * <p>
 * Instances run on the executor of {@link DownloadService} and never touch the
 * JavaFX Application Thread except through {@link Platform#runLater(Runnable)}.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
@RequiredArgsConstructor
public class DownloadJob implements Runnable {

    private static final String PROGRESS_PREFIX = "[VIDORA]";

    private static final String PROGRESS_TEMPLATE = "download:" + PROGRESS_PREFIX
            + "%(progress.downloaded_bytes)s;%(progress.total_bytes)s;"
            + "%(progress.total_bytes_estimate)s;%(progress.speed)s;%(progress.eta)s";

    private static final int ERROR_CONTEXT_LINES = 8;

    /** Observable state this job updates, also the download it tracks. */
    @Getter
    private final DownloadItem item;

    /** Used to find yt-dlp and FFmpeg. */
    private final BinaryLocator binaryLocator;

    /** Called on the JavaFX thread when the download succeeds. */
    private final Consumer<DownloadItem> onCompleted;

    private final Deque<String> recentOutput = new ArrayDeque<>();
    private volatile Process process;
    private volatile boolean cancelled;
    private Path resolvedFile;

    /**
     * Requests cancellation and stops yt-dlp together with any FFmpeg process it
     * started.
     */
    public void cancel() {
        cancelled = true;
        ProcessRunner.terminate(process);
        if (process == null) {
            update(() -> item.setStatus(DownloadStatus.CANCELLED));
        }
    }

    /**
     * Runs the download from start to finish on the calling worker thread.
     * Every failure is reported through the {@link DownloadItem} instead of
     * being thrown, so one failed download never stops the executor.
     */
    @Override
    public void run() {
        if (cancelled) {
            update(() -> item.setStatus(DownloadStatus.CANCELLED));
            return;
        }
        try {
            Files.createDirectories(item.getRequest().destination());
            update(() -> {
                item.setStatus(DownloadStatus.DOWNLOADING);
                item.setErrorMessage("");
            });

            process = ProcessRunner.start(buildCommand());
            readOutput();

            int exitCode = process.waitFor();
            finish(exitCode);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            update(() -> item.setStatus(DownloadStatus.CANCELLED));
        } catch (IOException ex) {
            fail(ex.getMessage());
        } catch (RuntimeException ex) {
            fail("Unexpected error: " + ex.getMessage());
        }
    }

    /**
     * Reads the merged output of yt-dlp line by line until the process closes
     * its stream.
     *
     * @throws IOException when the stream cannot be read
     */
    private void readOutput() throws IOException {
        try (BufferedReader reader = ProcessRunner.outputReader(process)) {
            String line;
            while ((line = reader.readLine()) != null) {
                handleLine(line);
            }
        }
    }

    /**
     * Dispatches one line of yt-dlp output: progress, or ordinary log output
     * kept for the output path, the processing status and error reporting.
     *
     * @param line the line as printed by yt-dlp, without its line separator
     */
    private void handleLine(String line) {
        if (line.startsWith(PROGRESS_PREFIX)) {
            handleProgress(line.substring(PROGRESS_PREFIX.length()));
            return;
        }

        rememberOutput(line);
        rememberFallbackFile(line);

        if (line.startsWith("[Merger]") || line.startsWith("[ExtractAudio]")
                || line.startsWith("[VideoConvertor]")) {
            update(() -> {
                item.setStatus(DownloadStatus.PROCESSING);
                item.setProgress(-1);
                item.setSpeed(-1);
                item.setEta(-1);
            });
        }
    }

    /**
     * Parses one progress line and publishes it to the download item.
     *
     * @param payload the part of the line after the Vidora progress prefix,
     *                fields separated by semicolons
     */
    private void handleProgress(String payload) {
        String[] parts = payload.split(";", -1);
        if (parts.length < 5) {
            return;
        }
        long downloaded = parseLong(parts[0]);
        long total = parseLong(parts[1]);
        if (total <= 0) {
            total = parseLong(parts[2]);
        }
        double speed = parseDouble(parts[3]);
        long eta = parseLong(parts[4]);

        long finalTotal = total;
        double ratio = finalTotal > 0 && downloaded >= 0 ? (double) downloaded / finalTotal : -1;

        update(() -> {
            if (item.getStatus() != DownloadStatus.DOWNLOADING) {
                item.setStatus(DownloadStatus.DOWNLOADING);
            }
            item.setDownloadedBytes(Math.max(downloaded, 0));
            item.setTotalBytes(finalTotal);
            item.setSpeed(speed);
            item.setEta(eta);
            item.setProgress(ratio);
        });
    }

    /**
     * Moves the download to its final state once yt-dlp exited.
     *
     * @param exitCode the exit code reported by yt-dlp
     */
    private void finish(int exitCode) {
        if (cancelled) {
            update(() -> {
                item.setStatus(DownloadStatus.CANCELLED);
                item.setProgress(0);
                item.setSpeed(-1);
                item.setEta(-1);
            });
            return;
        }
        if (exitCode != 0) {
            fail(extractError(exitCode));
            return;
        }

        Path file = resolvedFile;
        long size = sizeOf(file);
        update(() -> {
            item.setFilePath(file);
            if (size >= 0) {
                item.setTotalBytes(size);
                item.setDownloadedBytes(size);
            }
            item.setProgress(1);
            item.setSpeed(-1);
            item.setEta(-1);
            item.setStatus(DownloadStatus.COMPLETED);
            if (onCompleted != null) {
                onCompleted.accept(item);
            }
        });
    }

    /**
     * Marks the download as failed and shows the reason in the list.
     *
     * @param message the message to display, a default is used when it is blank
     */
    private void fail(String message) {
        update(() -> {
            item.setStatus(DownloadStatus.FAILED);
            item.setSpeed(-1);
            item.setEta(-1);
            item.setErrorMessage(message == null || message.isBlank()
                    ? "The download failed." : message);
        });
    }

    /**
     * Builds the yt-dlp command line for the selected quality and format,
     * including the templates Vidora parses progress and the output path from.
     *
     * @return the command and its arguments
     */
    private List<String> buildCommand() {
        DownloadRequest request = item.getRequest();
        OutputFormat format = request.outputFormat();
        String outputTemplate = request.destination()
                .resolve("%(title)s.%(ext)s")
                .toString();

        List<String> command = new ArrayList<>(List.of(
                binaryLocator.ytDlp(),
                "--no-playlist",
                "--no-color",
                "--newline",
                "--no-simulate",
                "--no-quiet",
                "--progress",
                /* yt-dlp drops characters its output encoding cannot represent,
                which corrupts the file path Vidora parses back out */
                "--encoding", "utf-8",

                /* Only deno is enabled by default, so node has to be added
                explicitly to solve the YouTube JS challenge */
                "--js-runtimes", "node",

                "--progress-template", PROGRESS_TEMPLATE,
                "--ffmpeg-location", binaryLocator.ffmpeg(),
                "-o", outputTemplate));

        if (format.isAudioOnly()) {
            command.addAll(List.of(
                    "-f", "bestaudio/best",
                    "-x",
                    "--audio-format", format.getExtension(),
                    "--audio-quality", "0"));
        } else {
            command.addAll(List.of(
                    "-f", videoSelector(request.quality().height(), format.getExtension()),
                    "--merge-output-format", format.getExtension()));
        }

        command.add(request.url());
        return command;
    }

    /**
     * Builds the yt-dlp format selector for a video download.
     * <p>
     * The selector always ends in a plain {@code best} fallback: sites such as
     * TikTok or Instagram often publish a single vertical format that no height
     * cap matches, and yt-dlp fails outright rather than picking something else.
     *
     * @param maxHeight maximum vertical resolution, 0 for the best available
     * @param extension extension of the chosen output container
     * @return the expression passed to the yt-dlp {@code -f} option
     */
    private String videoSelector(int maxHeight, String extension) {
        if (maxHeight <= 0) {
            return "bestvideo*+bestaudio/best";
        }
        String limit = "[height<=" + maxHeight + "]";
        if ("mp4".equals(extension)) {
            return "bestvideo*" + limit + "[ext=mp4]+bestaudio[ext=m4a]"
                    + "/bestvideo*" + limit + "+bestaudio"
                    + "/best" + limit
                    + "/best";
        }
        return "bestvideo*" + limit + "+bestaudio/best" + limit + "/best";
    }

    /**
     * Tracks the output path from the yt-dlp log lines. A merge or an audio
     * extraction replaces the per stream destination reported earlier, because
     * that one names a temporary stream file and not the final output.
     *
     * @param line the line as printed by yt-dlp
     */
    private void rememberFallbackFile(String line) {
        if (line.startsWith("[Merger] Merging formats into ")) {
            String value = line.substring("[Merger] Merging formats into ".length()).strip();
            resolvedFile = Paths.get(value.replace("\"", ""));
        } else if (line.startsWith("[ExtractAudio] Destination: ")) {
            resolvedFile = Paths.get(line.substring("[ExtractAudio] Destination: ".length()).strip());
        } else if (resolvedFile == null && line.startsWith("[download] Destination: ")) {
            resolvedFile = Paths.get(line.substring("[download] Destination: ".length()).strip());
        } else if (resolvedFile == null && line.startsWith("[download] ")
                && line.endsWith(" has already been downloaded")) {
            String value = line.substring("[download] ".length(),
                    line.length() - " has already been downloaded".length());
            resolvedFile = Paths.get(value.strip());
        }
    }

    /**
     * Keeps the last log lines so a failure can be explained to the user.
     *
     * @param line the line as printed by yt-dlp, blank lines are ignored
     */
    private void rememberOutput(String line) {
        if (line.isBlank()) {
            return;
        }
        recentOutput.addLast(line);
        while (recentOutput.size() > ERROR_CONTEXT_LINES) {
            recentOutput.removeFirst();
        }
    }

    /**
     * Picks the most useful message out of the last yt-dlp log lines.
     *
     * @param exitCode the exit code, used when no log line is available
     * @return the message to show in the download list
     */
    private String extractError(int exitCode) {
        for (String line : recentOutput) {
            if (line.contains("ERROR")) {
                return line.replace("ERROR:", "").strip();
            }
        }
        if (!recentOutput.isEmpty()) {
            return recentOutput.getLast();
        }
        return "yt-dlp exited with code " + exitCode + ".";
    }

    /**
     * Reads the size of the downloaded file.
     *
     * @param file the file produced by yt-dlp, may be null
     * @return the size in bytes, or -1 when it cannot be read
     */
    private long sizeOf(Path file) {
        if (file == null) {
            return -1;
        }
        try {
            return Files.size(file);
        } catch (IOException ex) {
            return -1;
        }
    }

    /**
     * Parses a progress field that yt-dlp may report as {@code NA}.
     *
     * @param value the raw field value
     * @return the parsed number, or -1 when the field is not a number
     */
    private long parseLong(String value) {
        try {
            return Long.parseLong(value.strip());
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    /**
     * Parses a decimal progress field that yt-dlp may report as {@code NA}.
     *
     * @param value the raw field value
     * @return the parsed number, or -1 when the field is not a number
     */
    private double parseDouble(String value) {
        try {
            return Double.parseDouble(value.strip());
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    /**
     * Publishes a change of the download item on the JavaFX Application Thread.
     *
     * @param action the mutation to apply to the item
     */
    private void update(Runnable action) {
        Platform.runLater(action);
    }
}
