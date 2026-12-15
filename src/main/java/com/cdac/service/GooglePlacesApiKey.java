package com.cdac.service;

import java.util.Arrays;

/** Reads one documented environment variable or property, trimming accidental whitespace. */
public final class GooglePlacesApiKey {
    private GooglePlacesApiKey() {}

    public static String resolve(String propertyValue, String environmentValue) {
        if (propertyValue != null && !propertyValue.isBlank()) {
            return propertyValue.strip();
        }
        return environmentValue == null ? "" : environmentValue.strip();
    }

    public static boolean configured(String key) {
        if (key == null || key.isBlank()) return false;
        String normalized = key.strip();
        return !normalized.contains("YOUR_") && !normalized.contains("PASTE")
                && !normalized.startsWith("${") && !normalized.equalsIgnoreCase("null");
    }
}
