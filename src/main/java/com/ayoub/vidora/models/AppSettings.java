package com.ayoub.vidora.models;


import com.ayoub.vidora.enums.OutputFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * User settings persisted between sessions.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class AppSettings {

    private String lastDownloadDirectory;
    private String defaultOutputFormat = OutputFormat.MP4.name();
    private String ytDlpPath;
    private String ffmpegPath;

    public String getLastDownloadDirectory() {
        return lastDownloadDirectory;
    }

    public void setLastDownloadDirectory(String lastDownloadDirectory) {
        this.lastDownloadDirectory = lastDownloadDirectory;
    }

    public String getDefaultOutputFormat() {
        return defaultOutputFormat;
    }

    public void setDefaultOutputFormat(String defaultOutputFormat) {
        this.defaultOutputFormat = defaultOutputFormat;
    }

    public String getYtDlpPath() {
        return ytDlpPath;
    }

    public void setYtDlpPath(String ytDlpPath) {
        this.ytDlpPath = ytDlpPath;
    }

    public String getFfmpegPath() {
        return ffmpegPath;
    }

    public void setFfmpegPath(String ffmpegPath) {
        this.ffmpegPath = ffmpegPath;
    }

    /**
     * Resolves the stored output format, falling back to MP4 when the stored
     * value is missing or unknown.
     *
     * @return the output format to preselect
     */
    public OutputFormat resolveOutputFormat() {
        if (defaultOutputFormat == null) {
            return OutputFormat.MP4;
        }
        try {
            return OutputFormat.valueOf(defaultOutputFormat);
        } catch (IllegalArgumentException ex) {
            return OutputFormat.MP4;
        }
    }
}

