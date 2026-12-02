package com.ayoub.vidora.services;


import com.ayoub.vidora.models.HistoryEntry;
import com.ayoub.vidora.repositories.HistoryRepository;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import lombok.Getter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Exposes the download history as an observable list the user interface binds
 * to, and persists every change.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public class HistoryService {

    private static final int MAX_ENTRIES = 200;

    private final HistoryRepository repository;

    /** Observable history, newest entry first. */
    @Getter
    private final ObservableList<HistoryEntry> entries = FXCollections.observableArrayList();

    /**
     * Loads the stored history.
     *
     * @param repository the persistence layer for the history
     */
    public HistoryService(HistoryRepository repository) {
        this.repository = repository;
        this.entries.addAll(repository.loadAll());
    }

    /**
     * Adds an entry at the top of the history. Safe to call from any thread.
     *
     * @param entry the completed download to record
     */
    public void add(HistoryEntry entry) {
        runOnFxThread(() -> {
            entries.add(0, entry);
            while (entries.size() > MAX_ENTRIES) {
                entries.remove(entries.size() - 1);
            }
            persist();
        });
    }

    /**
     * Removes a single entry.
     *
     * @param entry the entry to remove
     */
    public void remove(HistoryEntry entry) {
        entries.remove(entry);
        persist();
    }

    /**
     * Removes every entry.
     */
    public void clear() {
        entries.clear();
        persist();
    }

    /**
     * Writes the current history to disk, ignoring write failures so the
     * in-memory history stays usable.
     */
    private void persist() {
        List<HistoryEntry> snapshot = new ArrayList<>(entries);
        try {
            repository.saveAll(snapshot);
        } catch (IOException ignored) {
            // The in-memory history stays usable even when the file cannot be written.
        }
    }

    /**
     * Runs an action on the JavaFX Application Thread, immediately when the
     * caller is already on it.
     *
     * @param action the action to run
     */
    private void runOnFxThread(Runnable action) {
        if (Platform.isFxApplicationThread()) {
            action.run();
        } else {
            Platform.runLater(action);
        }
    }
}
