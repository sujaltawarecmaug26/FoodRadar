package com.cdac.service;

import java.util.regex.Pattern;

public final class PlaceIds {
    private static final Pattern PROVIDER_ID = Pattern.compile("[A-Za-z0-9_-]{1,180}");

    private PlaceIds() {}

    public static boolean isValid(String id) {
        return id != null && PROVIDER_ID.matcher(id).matches();
    }
}
