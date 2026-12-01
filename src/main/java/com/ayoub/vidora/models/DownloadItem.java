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

    /** the unique identifier of this download **/
    private final String id = UUID.randomUUID().toString();

    /** the request this item was created from **/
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

    public String getId() {
        return id;
    }

    public DownloadRequest getRequest() {
        return request;
    }

    public StringProperty titleProperty() {
        return title;
    }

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

    public ObjectProperty<DownloadStatus> statusProperty() {
        return status;
    }

    public DownloadStatus getStatus() {
        return status.get();
    }

    public void setStatus(DownloadStatus value) {
        status.set(value);
    }

    public DoubleProperty progressProperty() {
        return progress;
    }

    public void setProgress(double value) {
        progress.set(value);
    }

    public LongProperty downloadedBytesProperty() {
        return downloadedBytes;
    }

    public void setDownloadedBytes(long value) {
        downloadedBytes.set(value);
    }

    public LongProperty totalBytesProperty() {
        return totalBytes;
    }

    public long getTotalBytes() {
        return totalBytes.get();
    }

    public void setTotalBytes(long value) {
        totalBytes.set(value);
    }

    public DoubleProperty speedProperty() {
        return speed;
    }

    public void setSpeed(double value) {
        speed.set(value);
    }

    public LongProperty etaProperty() {
        return eta;
    }

    public void setEta(long value) {
        eta.set(value);
    }

    public ObjectProperty<Path> filePathProperty() {
        return filePath;
    }

    public Path getFilePath() {
        return filePath.get();
    }

    public void setFilePath(Path value) {
        filePath.set(value);
    }

    public StringProperty errorMessageProperty() {
        return errorMessage;
    }

    public String getErrorMessage() {
        return errorMessage.get();
    }

    public void setErrorMessage(String value) {
        errorMessage.set(value == null ? "" : value);
    }
}

