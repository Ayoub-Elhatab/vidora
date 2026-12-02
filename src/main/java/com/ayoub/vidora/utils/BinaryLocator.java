package com.ayoub.vidora.utils;


import com.ayoub.vidora.services.SettingsService;
import lombok.RequiredArgsConstructor;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.List;

/**
 * Finds the yt-dlp and FFmpeg executables.
 * <p>
 * Lookup order: the path configured in the settings, then a {@code bin}
 * directory next to the application, then the system PATH.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
@RequiredArgsConstructor
public class BinaryLocator {

    private static final String YT_DLP = "yt-dlp";
    private static final String FFMPEG = "ffmpeg";
    private static final Duration VERSION_TIMEOUT = Duration.ofSeconds(10);

    /** Used to read the paths the user configured explicitly. */
    private final SettingsService settingsService;

    private volatile String ytDlpCommand;
    private volatile String ffmpegCommand;

    /**
     * @return the command used to invoke yt-dlp
     */
    public String ytDlp() {
        if (ytDlpCommand == null) {
            ytDlpCommand = resolve(YT_DLP, settingsService.get().getYtDlpPath());
        }
        return ytDlpCommand;
    }

    /**
     * @return the command used to invoke FFmpeg
     */
    public String ffmpeg() {
        if (ffmpegCommand == null) {
            ffmpegCommand = resolve(FFMPEG, settingsService.get().getFfmpegPath());
        }
        return ffmpegCommand;
    }

    /**
     * Checks that yt-dlp can be executed.
     *
     * @return true when yt-dlp answers to {@code --version}
     */
    public boolean isYtDlpAvailable() {
        return canExecute(List.of(ytDlp(), "--version"));
    }

    /**
     * Checks that FFmpeg can be executed.
     *
     * @return true when FFmpeg answers to {@code -version}
     */
    public boolean isFfmpegAvailable() {
        return canExecute(List.of(ffmpeg(), "-version"));
    }

    /**
     * Clears the cached locations so the next call resolves them again, for
     * example after the configured paths changed.
     */
    public void refresh() {
        ytDlpCommand = null;
        ffmpegCommand = null;
    }

    /**
     * Resolves an executable from the configured path, the bundled {@code bin}
     * directory or the system PATH.
     *
     * @param name base name of the executable, without extension
     * @param configuredPath path stored in the settings, may be null or blank
     * @return an absolute path when the executable was found, otherwise the bare
     *         name so the operating system can still resolve it
     */
    private String resolve(String name, String configuredPath) {
        if (configuredPath != null && !configuredPath.isBlank()) {
            Path candidate = Paths.get(configuredPath);
            if (Files.isRegularFile(candidate)) {
                return candidate.toAbsolutePath().toString();
            }
        }

        String executable = AppPaths.isWindows() ? name + ".exe" : name;
        Path bundled = AppPaths.bundledBinDirectory().resolve(executable);
        if (Files.isRegularFile(bundled)) {
            return bundled.toAbsolutePath().toString();
        }

        String fromPath = searchSystemPath(executable);
        return fromPath != null ? fromPath : name;
    }

    /**
     * Looks for an executable in every directory of the PATH variable.
     *
     * @param executable file name to look for, extension included on Windows
     * @return the absolute path of the first match, or null when there is none
     */
    private String searchSystemPath(String executable) {
        String pathVariable = System.getenv("PATH");
        if (pathVariable == null) {
            return null;
        }
        for (String entry : pathVariable.split(java.io.File.pathSeparator)) {
            if (entry.isBlank()) {
                continue;
            }
            Path candidate = Paths.get(entry).resolve(executable);
            if (Files.isRegularFile(candidate)) {
                return candidate.toAbsolutePath().toString();
            }
        }
        return null;
    }

    /**
     * Runs a version command and reports whether it succeeded.
     *
     * @param command the command and its arguments
     * @return true when the process exited with code zero
     */
    private boolean canExecute(List<String> command) {
        try {
            return ProcessRunner.run(command, VERSION_TIMEOUT).isSuccess();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return false;
        } catch (Exception ex) {
            return false;
        }
    }
}
