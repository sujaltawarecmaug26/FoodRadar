package com.cdac.service;

import java.text.Normalizer;
import java.util.regex.Pattern;

public final class InputRules {
    public static final String NAME_ERROR = "Invalid username. Only letters and spaces are allowed.";
    public static final String EMAIL_ERROR = "Invalid email address. Please enter a valid email address such as suraj@gmail.com.";
    public static final String DUPLICATE = "This email address is already registered. Please log in instead.";
    public static final String AREA_ERROR = "Invalid location. Please enter a valid area, city or address.";
    public static final String NOT_FOUND = "Location not found. Please check the spelling or enter a more specific location.";

    // Vowel signs and viramas are combining marks in many Indian scripts.
    public static final String NAME = "(?=.{1,100}$)(?!.*[\\uFE0E\\uFE0F])\\p{L}[\\p{L}\\p{Mn}\\p{Mc}]*"
            + "(?: \\p{L}[\\p{L}\\p{Mn}\\p{Mc}]*)*";
    public static final String EMAIL = "(?=.{1,190}$)(?=[^@]{1,64}@)[a-zA-Z][a-zA-Z0-9_%+-]*"
            + "(?:\\.[a-zA-Z0-9_%+-]+)*@(?:[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?\\.)+"
            + "[a-zA-Z]{2,63}";
    public static final String AREA = "(?=.*\\p{L})[\\p{L}\\p{Mn}\\p{Mc}\\p{Nd} .,'’()/&+#\\-]{1,180}";
    private static final Pattern FULL_NAME = Pattern.compile(NAME);
    private static final Pattern LOGIN_EMAIL = Pattern.compile(EMAIL);
    private static final Pattern AREA_TEXT = Pattern.compile(AREA);

    private InputRules() {}

    public static String normalize(String value) {
        if (value == null) return null;
        return Normalizer.normalize(value, Normalizer.Form.NFC)
                .replaceAll("\\p{Zs}+", " ").replaceAll("^ | $", "");
    }

    public static boolean validName(String value) {
        String cleaned = normalize(value);
        return cleaned != null && cleaned.length() <= 100 && FULL_NAME.matcher(cleaned).matches();
    }

    public static boolean validLoginEmail(String value) {
        return value != null && value.length() <= 190 && LOGIN_EMAIL.matcher(value).matches();
    }

    public static boolean validArea(String value) {
        return value != null && value.length() <= 180 && AREA_TEXT.matcher(value).matches()
                && !"Current location".equalsIgnoreCase(value.strip());
    }

    public static boolean coordinates(Double lat, Double lng) {
        return lat != null && lng != null && Double.isFinite(lat) && Double.isFinite(lng)
                && Math.abs(lat) <= 90 && Math.abs(lng) <= 180;
    }
}
