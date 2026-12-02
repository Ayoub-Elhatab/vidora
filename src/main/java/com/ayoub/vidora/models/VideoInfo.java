package com.ayoub.vidora.models;


import lombok.Getter;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Metadata of a single video as returned by yt-dlp.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
@Getter
public class VideoInfo {

    /** Video identifier. */
    private final String id;

    /** Video title. */
    private final String title;

    /** Channel or uploader name. */
    private final String channel;

    /** Duration in seconds, 0 when unknown. */
    private final long durationSeconds;

    /** Absolute thumbnail URL, null when the video has none. */
    private final String thumbnailUrl;

    /** Canonical video URL. */
    private final String webpageUrl;

    /** Streams reported by yt-dlp, never null. */
    private final List<VideoFormat> formats;


    /**
     * Creates an immutable video description.
     *
     * @param id video identifier
     * @param title video title
     * @param channel channel or uploader name
     * @param durationSeconds duration in seconds, 0 when unknown
     * @param thumbnailUrl absolute thumbnail URL, may be null
     * @param webpageUrl canonical video URL
     * @param formats available streams, null is treated as an empty list
     */
    public VideoInfo(
            String id,
            String title,
            String channel,
            long durationSeconds,
            String thumbnailUrl,
            String webpageUrl,
            List<VideoFormat> formats) {
        this.id = id;
        this.title = title;
        this.channel = channel;
        this.durationSeconds = durationSeconds;
        this.thumbnailUrl = thumbnailUrl;
        this.webpageUrl = webpageUrl;
        this.formats = formats == null ? List.of() : List.copyOf(formats);
    }

    /**
     * Lists the distinct video resolutions offered for this video.
     *
     * @return heights in pixels, sorted from highest to lowest
     */
    public List<Integer> getAvailableHeights() {
        List<Integer> heights = formats.stream()
                .filter(VideoFormat::hasVideo)
                .map(VideoFormat::height)
                .filter(height -> height > 0)
                .distinct()
                .sorted(Comparator.reverseOrder())
                .toList();
        return heights.isEmpty() ? Collections.emptyList() : heights;
    }
}