package com.cdac.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InputRulesTest {
    @Test
    void loginEmailMustStartWithALetter() {
        assertTrue(InputRules.validLoginEmail("suraj@example.com"));
        assertFalse(InputRules.validLoginEmail("1suraj@example.com"));
        assertFalse(InputRules.validLoginEmail("12345"));
    }

    @Test
    void locationNeedsAtLeastOneLetterAndCanContainStreetNumbers() {
        assertTrue(InputRules.validArea("Kharghar"));
        assertTrue(InputRules.validArea("7th Street, Wakad"));
        assertFalse(InputRules.validArea("12345"));
        assertFalse(InputRules.validArea("   "));
        assertFalse(InputRules.validArea("a".repeat(181)));
    }
}
