package com.ayoub.vidora.models;


/**
 * A single downloadable stream reported by yt-dlp for a video.
 *
 * @param formatId yt-dlp format identifier
 * @param extension container extension of the stream
 * @param height vertical resolution in pixels, 0 when unknown or audio only
 * @param fps frames per second, 0 when unknown
 * @param videoCodec video codec name, {@code none} for audio only streams
 * @param audioCodec audio codec name, {@code none} for video only streams
 * @param fileSize size in bytes, -1 when yt-dlp did not report it
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public record VideoFormat(
        String formatId,
        String extension,
        int height,
        int fps,
        String videoCodec,
        String audioCodec,
        long fileSize
) {

    private static final String NONE = "none";

    /**
     * @return true when the stream carries a video track
     */
    public boolean hasVideo() {
        return videoCodec != null && !NONE.equalsIgnoreCase(videoCodec);
    }

    /**
     * @return true when the stream carries an audio track
     */
    public boolean hasAudio() {
        return audioCodec != null && !NONE.equalsIgnoreCase(audioCodec);
    }

    /**
     * @return a short label such as {@code 1080p60}, or the format id when the
     *         resolution is unknown
     */
    public String qualityLabel() {
        if (height <= 0) {
            return formatId;
        }
        return fps > 30 ? height + "p" + fps : height + "p";
    }
}
