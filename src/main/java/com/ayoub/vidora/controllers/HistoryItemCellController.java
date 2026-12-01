package com.ayoub.vidora.controllers;


import com.ayoub.vidora.models.HistoryEntry;
import com.ayoub.vidora.services.HistoryService;
import com.ayoub.vidora.utils.DesktopUtils;
import com.ayoub.vidora.utils.Dialogs;
import com.ayoub.vidora.utils.FormatUtils;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Renders a single history entry.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public class HistoryItemCellController {

    @FXML private Label titleLabel;
    @FXML private Label metaLabel;
    @FXML private Button openButton;
    @FXML private Button folderButton;

    private HistoryService historyService;
    private HistoryEntry entry;

    /**
     * @param historyService used to remove entries
     */
    public void init(HistoryService historyService) {
        this.historyService = historyService;
    }

    /**
     * Displays a history entry.
     *
     * @param value the entry to display
     */
    public void show(HistoryEntry value) {
        this.entry = value;
        titleLabel.setText(value.getTitle());
        metaLabel.setText(buildMeta(value));

        boolean fileMissing = resolvePath() == null;
        openButton.setDisable(fileMissing);
        folderButton.setDisable(fileMissing);
    }

    /**
     * Clears the displayed entry when the cell is reused.
     */
    public void clear() {
        entry = null;
        titleLabel.setText("");
        metaLabel.setText("");
    }

    /**
     * Opens the downloaded file.
     */
    @FXML
    private void openFile() {
        try {
            DesktopUtils.openFile(resolvePath());
        } catch (IOException ex) {
            Dialogs.error("Unable to open the file", ex.getMessage());
        }
    }

    /**
     * Opens the folder containing the downloaded file.
     */
    @FXML
    private void openFolder() {
        try {
            DesktopUtils.openContainingFolder(resolvePath());
        } catch (IOException ex) {
            Dialogs.error("Unable to open the folder", ex.getMessage());
        }
    }

    /**
     * Removes this entry from the history.
     */
    @FXML
    private void remove() {
        if (entry != null) {
            historyService.remove(entry);
        }
    }

    /**
     * Builds the secondary line of the cell: selection, size, date and a note
     * when the file is no longer on disk.
     *
     * @param value the entry being displayed
     * @return the text of the meta label
     */
    private String buildMeta(HistoryEntry value) {
        StringBuilder meta = new StringBuilder();
        if (value.getSelection() != null) {
            meta.append(value.getSelection()).append("  ·  ");
        }
        meta.append(FormatUtils.formatBytes(value.getFileSize()))
                .append("  ·  ")
                .append(FormatUtils.formatTimestamp(value.getCompletedAt()));
        if (resolvePath() == null) {
            meta.append("  ·  file moved or deleted");
        }
        return meta.toString();
    }

    /**
     * Resolves the stored file path of the displayed entry.
     *
     * @return the path when the file still exists, null otherwise
     */
    private Path resolvePath() {
        if (entry == null || entry.getFilePath() == null || entry.getFilePath().isBlank()) {
            return null;
        }
        Path path = Paths.get(entry.getFilePath());
        return Files.exists(path) ? path : null;
    }
}
