package com.cdac.service;

import com.cdac.dto.*;
import com.cdac.repository.UserRepository;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Proxy;

class ValidationTest {
    static final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @ParameterizedTest
    @ValueSource(strings={"Suraj","Suraj Chavan","Suraj Sayajirao Chavan","सूरज चव्हाण","સૂરજ","சுராஜ்","অমিত","രവി","   Suraj   Chavan  "})
    void acceptsNames(String name) {
        var request = new RegisterRequest();
        request.setName(name);
        assertTrue(InputRules.validName(name));
        assertTrue(validator.validateProperty(request, "name").isEmpty());
        assertFalse(request.getName().contains("  "));
    }

    @ParameterizedTest
    @ValueSource(strings={"1234","12suraj","suraj123","sur@aj","@suraj","suraj#chavan","  ","","A🙂","A_","A१","A\tB","A-B","\u093fabc"})
    void rejectsNames(String name) {
        var request = new RegisterRequest();
        request.setName(name);
        assertFalse(InputRules.validName(name));
        assertFalse(validator.validateProperty(request, "name").isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings={"suraj@gmail.com","suraj123@gmail.com","suraj.chavan@outlook.com","suraj_chavan@yahoo.co.in","Suraj+tag@sub-a.EXAMPLE.com"})
    void acceptsEmails(String email) { checkEmail(email, true); }

    @ParameterizedTest
    @ValueSource(strings={"123@gmailcom","suraj@gmailcom","surajgmail.com","suraj@@gmail.com","suraj@gmail.",
        "suraj@.com","suraj..chavan@gmail.com","123@gmail.com","x.@foo.in","x@-foo.in","x@foo-.in",
        "x@foo..in","x@foo.12","x@foo.i","x @foo.in"," x@foo.in","x@foo.in ","","x@_foo.in"})
    void rejectsEmails(String email) { checkEmail(email, false); }

    private void checkEmail(String email, boolean valid) {
        var registration = new RegisterRequest();
        var login = new LoginRequest();
        registration.setEmail(email);
        login.setEmail(email);
        assertEquals(valid, InputRules.validLoginEmail(email));
        assertEquals(valid, validator.validateProperty(registration, "email").isEmpty());
        assertEquals(valid, validator.validateProperty(login, "email").isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings={"Wakad, Pune","Kharghar, Navi Mumbai","Sector 17, Vashi","Phase 1, Hinjawadi",
            "Andheri West, Mumbai","7th Street, Pune","हिंजवडी","पुणे"})
    void permitsAreasForLookup(String query) {
        var request = new PlaceSearchRequest();
        request.setLocationText(query);
        assertTrue(validator.validate(request).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings={"1234","000000","@#$%","!!!","    ","","१२३","Current location","123🙂A"})
    void blocksInvalidAreas(String query) {
        var request = new PlaceSearchRequest();
        request.setLocationText(query);
        assertFalse(validator.validate(request).isEmpty());
    }

    @Test void coordinatesCannotBypassAreaChecks() {
        var request = new PlaceSearchRequest();
        request.setLatitude(18.0);
        assertFalse(request.isLocationValid());
        request.setLongitude(73.0);
        assertTrue(request.isLocationValid());
        request.setLocationText("123");
        assertFalse(request.isLocationValid());
        request.setLocationText("");
        request.setMode("text");
        assertFalse(request.isLocationValid());
        request.setMode("nearby");
        request.setLongitude(Double.NaN);
        assertFalse(request.isLocationValid());
        request.setLongitude(181d);
        assertFalse(request.isLocationValid());
    }

    private <T> T unused(Class<T> type) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
                (proxy, method, args) -> { throw new AssertionError("Unexpected call to " + method.getName()); }));
    }

    @Test void serviceRefusesInvalidRequestsBeforePersistence() {
        var repo = unused(UserRepository.class);
        var encoder = unused(PasswordEncoder.class);
        var accounts = new AccountServiceImpl(repo, encoder);
        var req = new RegisterRequest();
        req.setName("123");
        assertEquals(InputRules.NAME_ERROR, assertThrows(IllegalArgumentException.class, () -> accounts.register(req)).getMessage());
        req.setName("Suraj");
        req.setEmail("suraj@wrong");
        assertEquals(InputRules.EMAIL_ERROR, assertThrows(IllegalArgumentException.class, () -> accounts.register(req)).getMessage());
        req.setEmail("suraj@example.com");
        req.setPassword("12345678");
        req.setConfirmPassword("123456789");
        assertThrows(IllegalArgumentException.class, () -> accounts.register(req));
    }
}
