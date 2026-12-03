package com.ayoub.vidora.utils;


import java.net.URI;
import java.net.URISyntaxException;

/**
 * Checks that the text entered by the user looks like a media URL.
 * <p>
 * Which sites are actually supported is decided by yt-dlp, which covers a
 * thousand or so of them. This class only rejects input that cannot be a URL at
 * all, so the user gets an immediate answer instead of waiting for a process to
 * fail.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public final class UrlValidator {

    /**
     * Utility class, not meant to be instantiated.
     */
    private UrlValidator() {
    }

    /**
     * Checks that the given text is an http or https URL carrying a host.
     *
     * @param url the text entered by the user
     * @return true when yt-dlp can be asked about it
     */
    public static boolean isSupportedUrl(String url) {
        return host(url) != null;
    }

    /**
     * Extracts the host of a media URL, without any {@code www.} prefix.
     *
     * @param url the text entered by the user
     * @return the host, for example {@code tiktok.com}, or null when the text is
     *         not an http or https URL
     */
    public static String host(String url) {
        if (url == null || url.isBlank()) {
            return null;
        }
        try {
            URI uri = new URI(url.trim());
            String scheme = uri.getScheme();
            String host = uri.getHost();
            if (host == null || scheme == null) {
                return null;
            }
            if (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https")) {
                return null;
            }
            return host.startsWith("www.") ? host.substring(4) : host;
        } catch (URISyntaxException ex) {
            return null;
        }
    }
}