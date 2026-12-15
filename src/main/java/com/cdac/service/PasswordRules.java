package com.cdac.service;

import java.nio.charset.StandardCharsets;

public final class PasswordRules {
    public static final String MESSAGE = "Use at least 8 characters and at most 72 UTF-8 bytes.";

    private PasswordRules() {}

    public static boolean valid(String password) {
        return password != null && !password.isBlank() && password.length() >= 8
                && password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}
