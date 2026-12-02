package com.ayoub.vidora.utils;


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Resolves the directories Vidora reads from and writes to.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public final class AppPaths {

    private static final String CONFIG_DIRECTORY = ".vidora";

    /**
     * Utility class, not meant to be instantiated.
     */
    private AppPaths() {
    }

    /**
     * Returns the directory holding settings and history, creating it when needed.
     *
     * @return the configuration directory
     * @throws IOException when the directory cannot be created
     */
    public static Path configDirectory() throws IOException {
        Path directory = Paths.get(System.getProperty("user.home"), CONFIG_DIRECTORY);
        Files.createDirectories(directory);
        return directory;
    }

    /**
     * @return the default download directory, the user Downloads folder when it
     *         exists and the user home otherwise
     */
    public static Path defaultDownloadDirectory() {
        Path home = Paths.get(System.getProperty("user.home"));
        Path downloads = home.resolve("Downloads");
        return Files.isDirectory(downloads) ? downloads : home;
    }

    /**
     * @return the {@code bin} directory next to the running application, used to
     *         pick up bundled yt-dlp and FFmpeg executables
     */
    public static Path bundledBinDirectory() {
        return Paths.get(System.getProperty("user.dir"), "bin");
    }

    /**
     * @return true when the application runs on Windows
     */
    public static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase().contains("win");
    }
}
