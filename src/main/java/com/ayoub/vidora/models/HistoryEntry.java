package com.ayoub.vidora.models;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.nio.file.Path;

/**
 * One completed download, persisted in the local history file.
 * Kept as a mutable bean so Jackson can read and write it without extra modules.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class HistoryEntry {

    private String title;
    private String url;
    private String filePath;
    private String selection;
    private long fileSize;
    private long completedAt;

    /**
     * Required by Jackson.
     */
    public HistoryEntry() {
    }

    /**
     * Builds a history entry from a finished download.
     *
     * @param item the completed download
     * @return the entry to persist
     */
    public static HistoryEntry of(DownloadItem item) {
        HistoryEntry entry = new HistoryEntry();
        entry.setTitle(item.getTitle());
        entry.setUrl(item.getRequest().url());
        Path path = item.getFilePath();
        entry.setFilePath(path == null ? null : path.toString());
        entry.setSelection(item.getRequest().describeSelection());
        entry.setFileSize(item.getTotalBytes());
        entry.setCompletedAt(System.currentTimeMillis());
        return entry;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getSelection() {
        return selection;
    }

    public void setSelection(String selection) {
        this.selection = selection;
    }

    public long getFileSize() {
        return fileSize;
    }

    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }

    public long getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(long completedAt) {
        this.completedAt = completedAt;
    }
}

