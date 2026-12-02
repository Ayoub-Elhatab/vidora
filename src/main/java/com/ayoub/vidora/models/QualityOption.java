package com.ayoub.vidora.models;


/**
 * An entry of the quality combo box.
 *
 * @param label text shown to the user
 * @param height maximum vertical resolution, 0 means "best available"
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public record QualityOption(String label, int height) {

    /**
     * Builds the option that lets yt-dlp pick the highest quality.
     *
     * @return the "best available" option
     */
    public static QualityOption best() {
        return new QualityOption("Best available", 0);
    }

    /**
     * Builds an option for a fixed resolution.
     *
     * @param height vertical resolution in pixels
     * @return the matching option, for example {@code 1080p}
     */
    public static QualityOption of(int height) {
        return new QualityOption(height + "p", height);
    }

    /**
     * Used by the combo box to render this option.
     *
     * @return the label of this option
     */
    @Override
    public String toString() {
        return label;
    }
}
