package com.ayoub.vidora.utils;


import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Validates YouTube URLs entered by the user.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public final class UrlValidator {

    private static final Pattern YOUTUBE_PATTERN = Pattern.compile(
            "^(?:https?://)?(?:www\\.|m\\.)?(?:youtube\\.com/(?:watch\\?(?:.*&)?v=|shorts/|live/|embed/)"
                    + "([A-Za-z0-9_-]{11})|youtu\\.be/([A-Za-z0-9_-]{11}))(?:[?&#].*)?$");

    /**
     * Utility class, not meant to be instantiated.
     */
    private UrlValidator() {
    }

    /**
     * Checks that the given text is a YouTube video URL.
     *
     * @param url the text entered by the user
     * @return true when the URL points to a single YouTube video
     */
    public static boolean isValidYouTubeUrl(String url) {
        return extractVideoId(url) != null;
    }

    /**
     * Extracts the eleven character video identifier from a YouTube URL.
     *
     * @param url the text entered by the user
     * @return the video identifier, or null when the URL is not recognised
     */
    public static String extractVideoId(String url) {
        if (url == null || url.isBlank()) {
            return null;
        }
        Matcher matcher = YOUTUBE_PATTERN.matcher(url.trim());
        if (!matcher.matches()) {
            return null;
        }
        return matcher.group(1) != null ? matcher.group(1) : matcher.group(2);
    }
}
