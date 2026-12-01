package com.ayoub.vidora.services;


import com.ayoub.vidora.dtos.DownloadRequest;
import com.ayoub.vidora.enums.DownloadStatus;
import com.ayoub.vidora.enums.OutputFormat;
import com.ayoub.vidora.models.DownloadItem;
import com.ayoub.vidora.utils.BinaryLocator;
import com.ayoub.vidora.utils.ProcessRunner;
import javafx.application.Platform;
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
public class DownloadJob implements Runnable {

    private static final String PROGRESS_PREFIX = "[VIDORA]";
    private static final String FILE_PREFIX = "[VIDORA-FILE]";
    private static final String PROGRESS_TEMPLATE = "download:" + PROGRESS_PREFIX
            + "%(progress.downloaded_bytes)s;%(progress.total_bytes)s;"
            + "%(progress.total_bytes_estimate)s;%(progress.speed)s;%(progress.eta)s";

    private static final String PRINT_TEMPLATE = "after_move:" + FILE_PREFIX + "%(filepath)s";
    private static final int ERROR_CONTEXT_LINES = 8;

    private final DownloadItem item;
    private final BinaryLocator binaryLocator;
    private final Consumer<DownloadItem> onCompleted;

    private final Deque<String> recentOutput = new ArrayDeque<>();
    private volatile Process process;
    private volatile boolean cancelled;
    private Path resolvedFile;

    /**
     * @param item the observable state this job updates
     * @param binaryLocator used to find yt-dlp and FFmpeg
     * @param onCompleted called on the JavaFX thread when the download succeeds
     */
    public DownloadJob(DownloadItem item, BinaryLocator binaryLocator, Consumer<DownloadItem> onCompleted) {
        this.item = item;
        this.binaryLocator = binaryLocator;
        this.onCompleted = onCompleted;
    }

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
     * @return the download tracked by this job
     */
    public DownloadItem getItem() {
        return item;
    }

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

    private void readOutput() throws IOException {
        try (BufferedReader reader = ProcessRunner.outputReader(process)) {
            String line;
            while ((line = reader.readLine()) != null) {
                handleLine(line);
            }
        }
    }

    private void handleLine(String line) {
        if (line.startsWith(PROGRESS_PREFIX)) {
            handleProgress(line.substring(PROGRESS_PREFIX.length()));
            return;
        }
        if (line.startsWith(FILE_PREFIX)) {
            resolvedFile = Paths.get(line.substring(FILE_PREFIX.length()).strip());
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

    private void fail(String message) {
        update(() -> {
            item.setStatus(DownloadStatus.FAILED);
            item.setSpeed(-1);
            item.setEta(-1);
            item.setErrorMessage(message == null || message.isBlank()
                    ? "The download failed." : message);
        });
    }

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
                "--print", PRINT_TEMPLATE,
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

    private String videoSelector(int maxHeight, String extension) {
        if (maxHeight <= 0) {
            return "bestvideo*+bestaudio/best";
        }
        String limit = "[height<=" + maxHeight + "]";
        if ("mp4".equals(extension)) {
            return "bestvideo*" + limit + "[ext=mp4]+bestaudio[ext=m4a]"
                    + "/bestvideo*" + limit + "+bestaudio"
                    + "/best" + limit;
        }
        return "bestvideo*" + limit + "+bestaudio/best" + limit;
    }

    private void rememberFallbackFile(String line) {
        if (resolvedFile != null) {
            return;
        }
        if (line.startsWith("[download] Destination: ")) {
            resolvedFile = Paths.get(line.substring("[download] Destination: ".length()).strip());
        } else if (line.startsWith("[ExtractAudio] Destination: ")) {
            resolvedFile = Paths.get(line.substring("[ExtractAudio] Destination: ".length()).strip());
        } else if (line.startsWith("[Merger] Merging formats into ")) {
            String value = line.substring("[Merger] Merging formats into ".length()).strip();
            resolvedFile = Paths.get(value.replace("\"", ""));
        }
    }

    private void rememberOutput(String line) {
        if (line.isBlank()) {
            return;
        }
        recentOutput.addLast(line);
        while (recentOutput.size() > ERROR_CONTEXT_LINES) {
            recentOutput.removeFirst();
        }
    }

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

    private long parseLong(String value) {
        try {
            return Long.parseLong(value.strip());
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    private double parseDouble(String value) {
        try {
            return Double.parseDouble(value.strip());
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    private void update(Runnable action) {
        Platform.runLater(action);
    }
}
