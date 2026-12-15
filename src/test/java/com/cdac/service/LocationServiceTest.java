package com.cdac.service;

import com.cdac.dto.PlaceSearchRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class LocationServiceTest {
    private static final String FIRST = """
            {"formattedAddress":"Wakad, Maharashtra, India","location":{"latitude":18.6,"longitude":73.7},
             "addressComponents":[{"types":["sublocality_level_1"],"longText":"Wakad"},
              {"types":["administrative_area_level_1"],"longText":"Maharashtra"}]}
            """;
    private final RestClient.Builder builder = RestClient.builder().baseUrl("https://example.test");
    private final MockRestServiceServer google = MockRestServiceServer.bindTo(builder).build();
    private final PlaceSearchRequest form = new PlaceSearchRequest();
    private final MockEnvironment env = new MockEnvironment().withProperty("google.places.api-key","test-only");
    private final LocationService locations = service();

    private LocationService service() {
        return new LocationService(builder.build(), builder.build(), env,
                new DefaultListableBeanFactory().getBeanProvider(DemoPlaceCatalog.class), new LocationSelections());
    }

    @Test void reverseUsesGpsAndDoesNotGuessAbsentFields() {
        form.setLatitude(18.6);
        form.setLongitude(73.7);
        google.expect(requestTo("https://example.test/v4/geocode/location/18.6,73.7"))
                .andExpect(header("X-Goog-Api-Key","test-only"))
                .andRespond(withSuccess("{\"results\":["+FIRST+"]}", MediaType.APPLICATION_JSON));
        var result = locations.resolve(form);
        assertTrue(result.isGps());
        assertEquals("Wakad", result.getFields().get("Locality"));
        assertFalse(result.getFields().containsKey("PIN code"));
        assertEquals(2, result.getFields().size());
        google.verify();
    }

    @Test void selectionIsBoundToTheOriginalInput() {
        form.setLocationText("Wakad");
        google.expect(requestTo("https://example.test/v4/geocode/address/Wakad?regionCode=in"))
                .andRespond(withSuccess("{\"results\":["+FIRST+","+FIRST.replace("Wakad","Wakad East")+"]}", MediaType.APPLICATION_JSON));
        google.expect(requestTo("https://example.test/v4/geocode/address/unknown?regionCode=in"))
                .andRespond(withSuccess("{}",MediaType.APPLICATION_JSON));
        var choices = assertThrows(LocationException.class, () -> locations.resolve(form)).getChoices();
        assertEquals(2,choices.size());
        form.setSelection(choices.getLast().getSelection());
        assertTrue(locations.resolve(form).getAddress().startsWith("Wakad East"));
        form.setLocationText("unknown");
        assertEquals(InputRules.NOT_FOUND, assertThrows(LocationException.class, () -> locations.resolve(form)).getMessage());
        google.verify();
    }

    @Test void invalidLocationNeverCallsGoogle() {
        form.setLocationText("0000");
        assertEquals(InputRules.AREA_ERROR, assertThrows(LocationException.class, () -> locations.resolve(form)).getMessage());
        google.verify();
    }

    @Test void incompleteMatchesAreRejected() {
        form.setLocationText("badquery");
        google.expect(anything()).andRespond(withSuccess("{\"results\":[" +
                FIRST.replace("\"formattedAddress\"", "\"partialMatch\":true,\"formattedAddress\"")+"]}",MediaType.APPLICATION_JSON));
        assertEquals(InputRules.NOT_FOUND, assertThrows(LocationException.class, () -> locations.resolve(form)).getMessage());
    }

    @Test void postalFieldsAreUsedWhenAvailable() {
        form.setLocationText("Wakad");
        String response = FIRST.replace("\"addressComponents\"", "\"postalAddress\":{\"postalCode\":\"411057\"},\"addressComponents\"");
        google.expect(anything()).andRespond(withSuccess("{\"results\":["+response+"]}", MediaType.APPLICATION_JSON));
        assertEquals("411057", locations.resolve(form).getFields().get("PIN code"));
        google.verify();
    }

    @Test void missingKey() {
        env.setProperty("google.places.api-key","");
        form.setLocationText("Pune");
        assertEquals(LocationException.CONFIG, assertThrows(LocationException.class, () -> service().resolve(form)).getMessage());
    }

    @Test void providerErrorsAreSanitized() {
        form.setLocationText("Wakad");
        google.expect(anything()).andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS).body("internal diagnostic"));
        google.expect(anything()).andRespond(withStatus(HttpStatus.FORBIDDEN).body("internal diagnostic"));
        google.expect(anything()).andRespond(withException(new IOException("internal diagnostic")));
        for (var expected : new String[]{LocationException.QUOTA,LocationException.CONFIG,LocationException.UNAVAILABLE}) {
            assertEquals(expected, assertThrows(LocationException.class, () -> locations.resolve(form)).getMessage());
        }
        google.verify();
    }

    @Test void autocompleteFiltersUnusableSuggestions() {
        google.expect(requestTo("https://example.test/v1/places:autocomplete"))
                .andRespond(withSuccess("""
                   {"suggestions":[{"placePrediction":{"text":{"text":"Wakad, Pune"}}},
                    {"placePrediction":{"text":{"text":"1234"}}}]}
                   """, MediaType.APPLICATION_JSON));
        assertEquals(java.util.List.of("Wakad, Pune"), locations.suggestions("Wak"));
        google.verify();
    }
}
