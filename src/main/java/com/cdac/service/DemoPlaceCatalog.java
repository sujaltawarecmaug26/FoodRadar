package com.cdac.service;

import com.cdac.dto.PlaceSearchRequest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Locale;

@Component
@ConditionalOnProperty(name = "app.demo-places", havingValue = "true")
public class DemoPlaceCatalog {
    private final ObjectMapper mapper;
    private final JsonNode samples;

    public DemoPlaceCatalog(ObjectMapper mapper) throws IOException {
        this.mapper = mapper;
        try (var input = new ClassPathResource("demo-places.json").getInputStream()) {
            samples = mapper.readTree(input);
        }
    }

    public JsonNode search(PlaceSearchRequest request, boolean gpsSearch) {
        ObjectNode response = mapper.createObjectNode();
        var matches = response.putArray("places");
        for (var place : samples) {
            String address = place.path("formattedAddress").asText();
            String keywords = place.path("keywords").asText() + " " + place.path("displayName").path("text").asText();
            if ((gpsSearch || contains(address, request.getLocationText())) && contains(keywords, request.getKeyword())) {
                matches.add(place);
            }
        }
        return response;
    }

    public boolean hasArea(String area) {
        for (var place : samples) {
            if (contains(place.path("formattedAddress").asText(), area)) return true;
        }
        return false;
    }

    public JsonNode details(String id) {
        for (var place : samples) {
            if (place.path("id").asText().equals(id)) return place;
        }
        throw new IllegalStateException("This place is no longer available in the sample catalog.");
    }

    private boolean contains(String text, String query) {
        return query == null || text.toLowerCase(Locale.ROOT).contains(query.strip().toLowerCase(Locale.ROOT));
    }
}
