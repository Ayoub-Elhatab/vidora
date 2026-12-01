package com.ayoub.vidora.dtos;


import com.ayoub.vidora.enums.OutputFormat;
import com.ayoub.vidora.models.QualityOption;
import java.nio.file.Path;

/**
 * Everything the download service needs to start one download.
 *
 * @param url video URL
 * @param title video title, used as the display name of the download
 * @param quality selected quality option
 * @param outputFormat selected output container
 * @param destination directory the file is written to
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public record DownloadRequest(
        String url,
        String title,
        QualityOption quality,
        OutputFormat outputFormat,
        Path destination
) {

    /**
     * @return a short description of the selected options, for example
     *         {@code MP4 1080p} or {@code MP3}
     */
    public String describeSelection() {
        if (outputFormat.isAudioOnly()) {
            return outputFormat.getLabel();
        }
        return outputFormat.getLabel() + " " + quality.label();
    }
}

