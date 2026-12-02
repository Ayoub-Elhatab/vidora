package com.ayoub.vidora.repositories;


import com.ayoub.vidora.models.HistoryEntry;
import com.ayoub.vidora.utils.AppPaths;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads and writes the download history as JSON in the Vidora configuration
 * directory.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public class HistoryRepository {

    private static final String FILE_NAME = "history.json";

    private final ObjectMapper mapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    /**
     * Loads the stored history.
     *
     * @return the stored entries, newest first as they were saved, or an empty
     *         list when nothing is stored yet or the file cannot be read
     */
    public List<HistoryEntry> loadAll() {
        try {
            Path file = file();
            if (!Files.exists(file)) {
                return new ArrayList<>();
            }
            return mapper.readValue(file.toFile(), new TypeReference<List<HistoryEntry>>() {
            });
        } catch (IOException ex) {
            return new ArrayList<>();
        }
    }

    /**
     * Replaces the stored history with the given entries.
     *
     * @param entries the entries to persist
     * @throws IOException when the file cannot be written
     */
    public void saveAll(List<HistoryEntry> entries) throws IOException {
        mapper.writeValue(file().toFile(), entries);
    }

    /**
     * Resolves the JSON file backing the history, creating the configuration
     * directory when it does not exist yet.
     *
     * @return the absolute path of the file
     * @throws IOException when the configuration directory cannot be created
     */
    private Path file() throws IOException {
        return AppPaths.configDirectory().resolve(FILE_NAME);
    }
}
