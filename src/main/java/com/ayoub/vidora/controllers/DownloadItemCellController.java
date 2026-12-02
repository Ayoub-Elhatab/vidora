package com.ayoub.vidora.controllers;


import com.ayoub.vidora.enums.DownloadStatus;
import com.ayoub.vidora.models.DownloadItem;
import com.ayoub.vidora.services.DownloadService;
import com.ayoub.vidora.utils.DesktopUtils;
import com.ayoub.vidora.utils.Dialogs;
import com.ayoub.vidora.utils.FormatUtils;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import java.io.IOException;
import java.nio.file.Path;

/**
 * Renders a single download inside the download manager list.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public class DownloadItemCellController {

    private static final String CHIP_ACTIVE = "status-chip-active";
    private static final String CHIP_DONE = "status-chip-done";
    private static final String CHIP_ERROR = "status-chip-error";
    private static final String TEXT_ERROR = "text-error";

    @FXML private Label titleLabel;
    @FXML private Label statusLabel;
    @FXML private Label detailLabel;
    @FXML private Label selectionLabel;
    @FXML private ProgressBar progressBar;
    @FXML private Button openButton;
    @FXML private Button folderButton;
    @FXML private Button cancelButton;
    @FXML private Button removeButton;

    private DownloadService downloadService;
    private DownloadItem item;

    /**
     * @param downloadService used to cancel and remove downloads
     */
    public void init(DownloadService downloadService) {
        this.downloadService = downloadService;
    }

    /**
     * Binds the cell to a download.
     *
     * @param value the download to display
     */
    public void show(DownloadItem value) {
        clear();
        this.item = value;

        titleLabel.textProperty().bind(value.titleProperty());
        selectionLabel.setText(value.getRequest().describeSelection());
        progressBar.progressProperty().bind(value.progressProperty());
        statusLabel.textProperty().bind(Bindings.createStringBinding(
                () -> value.statusProperty().get().getLabel(), value.statusProperty()));

        detailLabel.textProperty().bind(Bindings.createStringBinding(
                () -> buildDetail(value),
                value.statusProperty(),
                value.progressProperty(),
                value.downloadedBytesProperty(),
                value.totalBytesProperty(),
                value.speedProperty(),
                value.etaProperty(),
                value.errorMessageProperty()));

        value.statusProperty().addListener(statusListener);
        applyStatusStyle(value.getStatus());

        BooleanBinding completed = Bindings.createBooleanBinding(
                () -> value.getStatus() == DownloadStatus.COMPLETED && value.getFilePath() != null,
                value.statusProperty(), value.filePathProperty());
        BooleanBinding active = Bindings.createBooleanBinding(
                () -> value.getStatus().isActive(), value.statusProperty());

        bindVisibility(openButton, completed);
        bindVisibility(folderButton, completed);
        bindVisibility(cancelButton, active);
        bindVisibility(removeButton, active.not());
    }

    /**
     * Releases every binding so the cell can be reused by the list view.
     */
    public void clear() {
        if (item != null) {
            item.statusProperty().removeListener(statusListener);
        }
        titleLabel.textProperty().unbind();
        statusLabel.textProperty().unbind();
        detailLabel.textProperty().unbind();
        progressBar.progressProperty().unbind();
        unbindVisibility(openButton);
        unbindVisibility(folderButton);
        unbindVisibility(cancelButton);
        unbindVisibility(removeButton);
        item = null;
    }

    /**
     * Opens the downloaded file.
     */
    @FXML
    private void openFile() {
        Path path = item == null ? null : item.getFilePath();
        try {
            DesktopUtils.openFile(path);
        } catch (IOException ex) {
            Dialogs.error("Unable to open the file", ex.getMessage());
        }
    }

    /**
     * Opens the folder containing the downloaded file.
     */
    @FXML
    private void openFolder() {
        Path path = item == null ? null : item.getFilePath();
        try {
            DesktopUtils.openContainingFolder(path);
        } catch (IOException ex) {
            Dialogs.error("Unable to open the folder", ex.getMessage());
        }
    }

    /**
     * Cancels the download.
     */
    @FXML
    private void cancel() {
        if (item != null) {
            downloadService.cancel(item);
        }
    }

    /**
     * Removes the download from the list.
     */
    @FXML
    private void remove() {
        if (item != null) {
            downloadService.remove(item);
        }
    }

    private final ChangeListener<DownloadStatus> statusListener =
            (observable, previous, current) -> applyStatusStyle(current);

    /**
     * Builds the secondary line of the cell for the current status: queue
     * position, percentage and transfer figures, final size or error message.
     *
     * @param value the download being displayed
     * @return the text of the detail label
     */
    private String buildDetail(DownloadItem value) {
        DownloadStatus status = value.getStatus();
        if (status == DownloadStatus.FAILED) {
            return value.getErrorMessage();
        }
        if (status == DownloadStatus.PENDING) {
            return "Waiting in the queue";
        }
        if (status == DownloadStatus.CANCELLED) {
            return "Cancelled by the user";
        }
        if (status == DownloadStatus.PROCESSING) {
            return "Merging streams with FFmpeg";
        }
        if (status == DownloadStatus.COMPLETED) {
            Path path = value.getFilePath();
            String size = FormatUtils.formatBytes(value.getTotalBytes());
            return path == null ? size : size + "  ·  " + path;
        }
        return FormatUtils.formatPercent(value.progressProperty().get())
                + "  ·  " + FormatUtils.formatBytes(value.downloadedBytesProperty().get())
                + " of " + FormatUtils.formatBytes(value.getTotalBytes())
                + "  ·  " + FormatUtils.formatSpeed(value.speedProperty().get())
                + "  ·  ETA " + FormatUtils.formatDuration(value.etaProperty().get());
    }

    /**
     * Colours the status chip and the detail label to match the status.
     *
     * @param status the status to render, null clears the styling
     */
    private void applyStatusStyle(DownloadStatus status) {
        statusLabel.getStyleClass().removeAll(CHIP_ACTIVE, CHIP_DONE, CHIP_ERROR);
        detailLabel.getStyleClass().remove(TEXT_ERROR);

        if (status == null) {
            return;
        }
        switch (status) {
            case DOWNLOADING, PROCESSING -> statusLabel.getStyleClass().add(CHIP_ACTIVE);
            case COMPLETED -> statusLabel.getStyleClass().add(CHIP_DONE);
            case FAILED -> {
                statusLabel.getStyleClass().add(CHIP_ERROR);
                detailLabel.getStyleClass().add(TEXT_ERROR);
            }
            default -> {
                // PENDING and CANCELLED keep the neutral chip style.
            }
        }
    }

    /**
     * Shows a button only while a condition holds, and removes it from the
     * layout when it is hidden.
     *
     * @param node the button to control
     * @param condition the condition the visibility follows
     */
    private void bindVisibility(Node node, BooleanBinding condition) {
        node.visibleProperty().bind(condition);
        node.managedProperty().bind(condition);
    }

    /**
     * Releases the visibility bindings of a button so the cell can be reused.
     *
     * @param node the button to release
     */
    private void unbindVisibility(Node node) {
        node.visibleProperty().unbind();
        node.managedProperty().unbind();
        node.setVisible(false);
        node.setManaged(false);
    }
}
