package com.cdac.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GooglePlacesApiKeyTest {
    @Test
    void acceptsTheStsEnvironmentVariableAndTrimsWhitespace() {
        String key = GooglePlacesApiKey.resolve(null, "  live-key  ");

        assertEquals("live-key", key);
        assertTrue(GooglePlacesApiKey.configured(key));
    }

    @Test
    void propertyValueTakesPrecedenceAndIsTrimmed() {
        assertEquals("property-key", GooglePlacesApiKey.resolve(" property-key ", "environment-key"));
    }

    @Test
    void missingAndPlaceholderValuesAreNotConfigured() {
        assertFalse(GooglePlacesApiKey.configured(""));
        assertFalse(GooglePlacesApiKey.configured("YOUR_API_KEY"));
        assertFalse(GooglePlacesApiKey.configured("PASTE_KEY_HERE"));
        assertTrue(GooglePlacesApiKey.configured("AIzaActualLookingValue"));
    }

    @Test
    void emptyEnvironmentVariableResolvesAsMissing() {
        assertEquals("", GooglePlacesApiKey.resolve(null, "   "));
    }
}
