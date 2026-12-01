package com.ayoub.vidora.models;


import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Metadata of a single video as returned by yt-dlp.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public class VideoInfo {

    private final String id;
    private final String title;
    private final String channel;
    private final long durationSeconds;
    private final String thumbnailUrl;
    private final String webpageUrl;
    private final List<VideoFormat> formats;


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

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getChannel() {
        return channel;
    }

    public long getDurationSeconds() {
        return durationSeconds;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public String getWebpageUrl() {
        return webpageUrl;
    }

    public List<VideoFormat> getFormats() {
        return formats;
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
