package com.ayoub.vidora.enums;


/**
 * Output container selected by the user.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public enum OutputFormat {

    /** Video, MP4 container. */
    MP4("MP4", "mp4", false),

    /** Video, Matroska container. */
    MKV("MKV", "mkv", false),

    /** Video, WebM container. */
    WEBM("WebM", "webm", false),

    /** Audio only, MP3 encoded by FFmpeg. */
    MP3("MP3 (audio only)", "mp3", true),

    /** Audio only, M4A encoded by FFmpeg. */
    M4A("M4A (audio only)", "m4a", true);

    private final String label;
    private final String extension;
    private final boolean audioOnly;

    OutputFormat(String label, String extension, boolean audioOnly) {
        this.label = label;
        this.extension = extension;
        this.audioOnly = audioOnly;
    }

    /**
     * @return the text shown in the format combo box
     */
    public String getLabel() {
        return label;
    }

    /**
     * @return the file extension produced for this format
     */
    public String getExtension() {
        return extension;
    }

    /**
     * @return true when only the audio track is kept
     */
    public boolean isAudioOnly() {
        return audioOnly;
    }

    /**
     * Used by the combo box to render this constant.
     *
     * @return the label of this format
     */
    @Override
    public String toString() {
        return label;
    }
}

