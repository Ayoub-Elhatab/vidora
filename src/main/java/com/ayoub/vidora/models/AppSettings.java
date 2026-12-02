package com.ayoub.vidora.models;


import com.ayoub.vidora.enums.OutputFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

/**
 * User settings persisted between sessions.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class AppSettings {

    /** Directory used for the previous download, null on the first run. */
    private String lastDownloadDirectory;

    /** Name of the last selected {@link OutputFormat} constant. */
    private String defaultOutputFormat = OutputFormat.MP4.name();

    /** Explicit yt-dlp executable path, null when it is resolved automatically. */
    private String ytDlpPath;

    /** Explicit FFmpeg executable path, null when it is resolved automatically. */
    private String ffmpegPath;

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