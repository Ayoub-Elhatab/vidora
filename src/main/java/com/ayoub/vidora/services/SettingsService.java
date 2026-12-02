package com.ayoub.vidora.services;


import com.ayoub.vidora.models.AppSettings;
import com.ayoub.vidora.enums.OutputFormat;
import com.ayoub.vidora.repositories.SettingsRepository;
import com.ayoub.vidora.utils.AppPaths;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Keeps the user settings in memory and persists them when they change.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public class SettingsService {

    private final SettingsRepository repository;
    private final AppSettings settings;

    /**
     * @param repository the persistence layer for settings
     */
    public SettingsService(SettingsRepository repository) {
        this.repository = repository;
        this.settings = repository.load();
    }

    /**
     * @return the current settings
     */
    public AppSettings get() {
        return settings;
    }

    /**
     * Resolves the directory to preselect in the destination field.
     *
     * @return the last used directory when it still exists, the default
     *         download directory otherwise
     */
    public Path resolveDownloadDirectory() {
        String stored = settings.getLastDownloadDirectory();
        if (stored != null && !stored.isBlank()) {
            Path path = Paths.get(stored);
            if (Files.isDirectory(path)) {
                return path;
            }
        }
        return AppPaths.defaultDownloadDirectory();
    }

    /**
     * Stores the directory used for the latest download.
     *
     * @param directory the directory the user selected
     */
    public void rememberDownloadDirectory(Path directory) {
        if (directory == null) {
            return;
        }
        settings.setLastDownloadDirectory(directory.toAbsolutePath().toString());
        persist();
    }

    /**
     * Stores the output format used for the latest download.
     *
     * @param format the format the user selected
     */
    public void rememberOutputFormat(OutputFormat format) {
        if (format == null) {
            return;
        }
        settings.setDefaultOutputFormat(format.name());
        persist();
    }

    /**
     * Writes the settings to disk, ignoring write failures so a read-only
     * configuration folder never blocks the user.
     */
    private void persist() {
        try {
            repository.save(settings);
        } catch (IOException ignored) {
            // Settings are a convenience, a failed write must not stop the user.
        }
    }
}
