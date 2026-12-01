package com.ayoub.vidora.enums;


/**
 * Lifecycle state of a download.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public enum DownloadStatus {

    /** Queued, waiting for a free worker. */
    PENDING("Pending"),

    /** Streams are being transferred. */
    DOWNLOADING("Downloading"),

    /** FFmpeg is merging streams or converting audio. */
    PROCESSING("Processing"),

    /** The output file is ready. */
    COMPLETED("Completed"),

    /** The download stopped because of an error. */
    FAILED("Failed"),

    /** The user cancelled the download. */
    CANCELLED("Cancelled");

    private final String label;

    DownloadStatus(String label) {
        this.label = label;
    }

    /**
     * @return the text shown in the user interface
     */
    public String getLabel() {
        return label;
    }

    /**
     * @return true while the download still occupies a worker
     */
    public boolean isActive() {
        return this == PENDING || this == DOWNLOADING || this == PROCESSING;
    }
}
