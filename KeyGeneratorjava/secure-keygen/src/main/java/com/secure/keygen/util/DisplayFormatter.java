package com.secure.keygen.util;

/**
 * Utility for formatting long Base64/hex strings for readable console output.
 */
public final class DisplayFormatter {

    private static final int DEFAULT_MAX_LENGTH = 80;

    private DisplayFormatter() {
        // Utility class; no instances.
    }

    public static String truncate(String value) {
        return truncate(value, DEFAULT_MAX_LENGTH);
    }

    public static String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength) + "... [truncated, " + value.length() + " chars total]";
    }
}
