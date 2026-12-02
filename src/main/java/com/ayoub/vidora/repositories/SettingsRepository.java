package com.ayoub.vidora.repositories;


import com.ayoub.vidora.models.AppSettings;
import com.ayoub.vidora.utils.AppPaths;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Reads and writes the user settings as JSON in the Vidora configuration
 * directory.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public class SettingsRepository {

    private static final String FILE_NAME = "settings.json";

    private final ObjectMapper mapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    /**
     * Loads the stored settings.
     *
     * @return the stored settings, or defaults when nothing is stored yet or the
     *         file cannot be read
     */
    public AppSettings load() {
        try {
            Path file = file();
            if (!Files.exists(file)) {
                return new AppSettings();
            }
            return mapper.readValue(file.toFile(), AppSettings.class);
        } catch (IOException ex) {
            return new AppSettings();
        }
    }

    /**
     * Writes the settings to disk.
     *
     * @param settings the settings to persist
     * @throws IOException when the file cannot be written
     */
    public void save(AppSettings settings) throws IOException {
        mapper.writeValue(file().toFile(), settings);
    }

    /**
     * Resolves the JSON file backing the settings, creating the configuration
     * directory when it does not exist yet.
     *
     * @return the absolute path of the file
     * @throws IOException when the configuration directory cannot be created
     */
    private Path file() throws IOException {
        return AppPaths.configDirectory().resolve(FILE_NAME);
    }
}
