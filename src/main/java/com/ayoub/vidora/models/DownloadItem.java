package com.ayoub.vidora.models;


import com.ayoub.vidora.dtos.DownloadRequest;
import com.ayoub.vidora.enums.DownloadStatus;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.LongProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import lombok.Getter;

import java.nio.file.Path;
import java.util.UUID;

/**
 * Observable state of one download, bound directly to the download list cells.
 * All properties must only be written from the JavaFX Application Thread.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public class DownloadItem {

    /** Unique identifier of this download. */
    @Getter
    private final String id = UUID.randomUUID().toString();

    /** Request this item was created from. */
    @Getter
    private final DownloadRequest request;

    private final StringProperty title = new SimpleStringProperty();
    private final ObjectProperty<DownloadStatus> status =  new SimpleObjectProperty<>(DownloadStatus.PENDING);
    private final DoubleProperty progress = new SimpleDoubleProperty(0);
    private final LongProperty downloadedBytes = new SimpleLongProperty(0);
    private final LongProperty totalBytes = new SimpleLongProperty(-1);
    private final DoubleProperty speed = new SimpleDoubleProperty(-1);

    /** the remaining time property in seconds, -1 when unknown **/
    private final LongProperty eta = new SimpleLongProperty(-1);
    private final ObjectProperty<Path> filePath = new SimpleObjectProperty<>();
    private final StringProperty errorMessage = new SimpleStringProperty("");

    /**
     * Creates an item in the {@link DownloadStatus#PENDING} state.
     *
     * @param request the request this item tracks
     */
    public DownloadItem(DownloadRequest request) {
        this.request = request;
        this.title.set(request.title());
    }

    /**
     * @return the display name property
     */
    public StringProperty titleProperty() {
        return title;
    }

    /**
     * @return the display name
     */
    public String getTitle() {
        return title.get();
    }

    /**
     * Updates the display name, used once yt-dlp reports the real title.
     *
     * @param value new display name
     */
    public void setTitle(String value) {
        title.set(value);
    }

    /**
     * @return the status property
     */
    public ObjectProperty<DownloadStatus> statusProperty() {
        return status;
    }

    /**
     * @return the current status
     */
    public DownloadStatus getStatus() {
        return status.get();
    }

    /**
     * @param value new status
     */
    public void setStatus(DownloadStatus value) {
        status.set(value);
    }

    /**
     * @return the progress property, between 0 and 1, -1 when indeterminate
     */
    public DoubleProperty progressProperty() {
        return progress;
    }

    /**
     * @param value new progress between 0 and 1, -1 when indeterminate
     */
    public void setProgress(double value) {
        progress.set(value);
    }

    /**
     * @return the transferred bytes property
     */
    public LongProperty downloadedBytesProperty() {
        return downloadedBytes;
    }

    /**
     * @param value transferred bytes
     */
    public void setDownloadedBytes(long value) {
        downloadedBytes.set(value);
    }

    /**
     * @return the total size property, -1 when unknown
     */
    public LongProperty totalBytesProperty() {
        return totalBytes;
    }

    /**
     * @return the total size in bytes, -1 when unknown
     */
    public long getTotalBytes() {
        return totalBytes.get();
    }

    /**
     * @param value total size in bytes, -1 when unknown
     */
    public void setTotalBytes(long value) {
        totalBytes.set(value);
    }

    /**
     * @return the speed property in bytes per second, -1 when unknown
     */
    public DoubleProperty speedProperty() {
        return speed;
    }

    /**
     * @param value speed in bytes per second, -1 when unknown
     */
    public void setSpeed(double value) {
        speed.set(value);
    }

    /**
     * @return the remaining time property in seconds, -1 when unknown
     */
    public LongProperty etaProperty() {
        return eta;
    }

    /**
     * @param value remaining time in seconds, -1 when unknown
     */
    public void setEta(long value) {
        eta.set(value);
    }

    /**
     * @return the output file property, set once the download completes
     */
    public ObjectProperty<Path> filePathProperty() {
        return filePath;
    }

    /**
     * @return the output file, null until the download completes
     */
    public Path getFilePath() {
        return filePath.get();
    }

    /**
     * @param value the output file
     */
    public void setFilePath(Path value) {
        filePath.set(value);
    }

    /**
     * @return the error message property, empty when no error occurred
     */
    public StringProperty errorMessageProperty() {
        return errorMessage;
    }

    /**
     * @return the error message, empty when no error occurred
     */
    public String getErrorMessage() {
        return errorMessage.get();
    }

    /**
     * @param value the error message to display, null is stored as an empty text
     */
    public void setErrorMessage(String value) {
        errorMessage.set(value == null ? "" : value);
    }
}

