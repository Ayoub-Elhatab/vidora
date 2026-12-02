package com.ayoub.vidora.utils;


import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Formats sizes, speeds, durations and timestamps for display.
 *
 * @author Ayoub Elhatab
 * LinkedIn: <a href="https://www.linkedin.com/in/ayoub-elhatab/">Ayoub Elhatab</a>
 */
public final class FormatUtils {

    private static final String[] UNITS = {"B", "KB", "MB", "GB", "TB"};
    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(ZoneId.systemDefault());

    /**
     * Utility class, not meant to be instantiated.
     */
    private FormatUtils() {
    }

    /**
     * Formats a byte count using binary multiples.
     *
     * @param bytes the value to format, negative when unknown
     * @return a string such as {@code 48.2 MB}, or {@code --} when unknown
     */
    public static String formatBytes(long bytes) {
        if (bytes < 0) {
            return "--";
        }
        double value = bytes;
        int unit = 0;
        while (value >= 1024 && unit < UNITS.length - 1) {
            value /= 1024;
            unit++;
        }
        return unit == 0
                ? String.format(Locale.US, "%d %s", (long) value, UNITS[unit])
                : String.format(Locale.US, "%.1f %s", value, UNITS[unit]);
    }

    /**
     * Formats a transfer speed.
     *
     * @param bytesPerSecond the speed, negative when unknown
     * @return a string such as {@code 2.1 MB/s}, or {@code --} when unknown
     */
    public static String formatSpeed(double bytesPerSecond) {
        if (bytesPerSecond < 0) {
            return "--";
        }
        return formatBytes((long) bytesPerSecond) + "/s";
    }

    /**
     * Formats a duration in seconds.
     *
     * @param seconds the duration, negative when unknown
     * @return a string such as {@code 04:21} or {@code 1:02:33}
     */
    public static String formatDuration(long seconds) {
        if (seconds < 0) {
            return "--";
        }
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        long remaining = seconds % 60;
        return hours > 0
                ? String.format(Locale.US, "%d:%02d:%02d", hours, minutes, remaining)
                : String.format(Locale.US, "%02d:%02d", minutes, remaining);
    }

    /**
     * Formats an epoch timestamp.
     *
     * @param epochMilli the timestamp in milliseconds
     * @return a string such as {@code 30/11/2026 17:40}
     */
    public static String formatTimestamp(long epochMilli) {
        return TIMESTAMP_FORMAT.format(Instant.ofEpochMilli(epochMilli));
    }

    /**
     * Formats a progress ratio as a percentage.
     *
     * @param ratio the progress between 0 and 1, negative when unknown
     * @return a string such as {@code 42.5%}, or {@code --} when unknown
     */
    public static String formatPercent(double ratio) {
        if (ratio < 0) {
            return "--";
        }
        return String.format(Locale.US, "%.1f%%", Math.min(ratio, 1) * 100);
    }
}
