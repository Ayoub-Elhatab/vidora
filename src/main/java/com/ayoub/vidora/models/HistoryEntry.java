package com.ayoub.vidora.models;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.nio.file.Path;

/**
 * One completed download, persisted in the local history file.
 * Kept as a mutable bean so Jackson can read and write it without extra modules.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
@Getter
@Setter
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class HistoryEntry {

    /** Video title. */
    private String title;

    /** Source video URL. */
    private String url;

    /** Absolute path of the downloaded file, null when it is unknown. */
    private String filePath;

    /** Format and quality chosen by the user, for example {@code MP4 1080p}. */
    private String selection;

    /** File size in bytes, -1 when unknown. */
    private long fileSize;

    /** Completion timestamp in epoch milliseconds. */
    private long completedAt;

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
}