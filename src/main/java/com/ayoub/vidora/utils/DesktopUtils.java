package com.ayoub.vidora.utils;


import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Opens downloaded files and their containing folders with the system file
 * manager.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public final class DesktopUtils {

    /**
     * Utility class, not meant to be instantiated.
     */
    private DesktopUtils() {
    }

    /**
     * Opens a file with the default application.
     *
     * @param file the file to open
     * @throws IOException when the file is missing or cannot be opened
     */
    public static void openFile(Path file) throws IOException {
        requireExisting(file);
        if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
            Desktop.getDesktop().open(file.toFile());
            return;
        }
        throw new IOException("Opening files is not supported on this system.");
    }

    /**
     * Opens the folder containing a file and selects the file when the platform
     * supports it.
     *
     * @param file the downloaded file
     * @throws IOException when the file is missing or the folder cannot be opened
     */
    public static void openContainingFolder(Path file) throws IOException {
        requireExisting(file);
        Path parent = file.toAbsolutePath().getParent();
        if (parent == null) {
            throw new IOException("The file has no parent folder.");
        }

        if (AppPaths.isWindows()) {
            new ProcessBuilder(List.of("explorer.exe", "/select,", file.toAbsolutePath().toString())).start();
            return;
        }
        if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
            Desktop.getDesktop().open(parent.toFile());
            return;
        }
        throw new IOException("Opening folders is not supported on this system.");
    }

    /**
     * Checks that a file is still on disk before trying to open it.
     *
     * @param file the file to check, may be null
     * @throws IOException when the file is null or no longer exists
     */
    private static void requireExisting(Path file) throws IOException {
        if (file == null || !Files.exists(file)) {
            throw new IOException("The file no longer exists on disk.");
        }
    }

    /**
     * Opens a web address in the default browser.
     *
     * @param url the absolute http or https address
     * @throws IOException when the address is unusable or the system has no
     *                     browser to open it with
     */
    public static void openUrl(String url) throws IOException {
        if (url == null || url.isBlank()) {
            throw new IOException("The link is empty.");
        }
        if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            try {
                Desktop.getDesktop().browse(new URI(url.trim()));
                return;
            } catch (URISyntaxException ex) {
                throw new IOException("The link is not a valid address: " + url, ex);
            }
        }
        throw new IOException("Opening links is not supported on this system.");
    }
}
