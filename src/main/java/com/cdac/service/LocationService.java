package com.cdac.service;

import com.cdac.dto.PlaceSearchRequest;
import com.cdac.dto.ResolvedLocation;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import java.util.*;

@Service
public class LocationService {
    private final RestClient geocoder;
    private final RestClient places;
    private final String key;
    private final boolean autocomplete;
    private final DemoPlaceCatalog demo;
    private final LocationSelections selections;

    public LocationService(@Qualifier("geocodingRestClient") RestClient geocoder,
                           @Qualifier("googlePlacesRestClient") RestClient places,
                           Environment env, ObjectProvider<DemoPlaceCatalog> catalog,
                           LocationSelections selections) {
        this.geocoder = geocoder;
        this.places = places;
        this.key = GooglePlacesApiKey.resolve(env.getProperty("google.places.api-key"),
                env.getProperty("GOOGLE_MAPS_API_KEY"));
        this.autocomplete = env.getProperty("google.places.autocomplete", Boolean.class, true);
        this.demo = catalog.getIfAvailable();
        this.selections = selections;
    }

    public ResolvedLocation resolve(PlaceSearchRequest request) {
        if (!request.isLocationValid()) throw new LocationException(InputRules.AREA_ERROR);
        ResolvedLocation preview = selections.find(request);
        if (preview != null) return preview;
        // Plain forms, expired selections and edited queries require a fresh lookup.
        var matches = preview(request);
        if (matches.size() > 1) throw new LocationException(matches);
        return matches.getFirst();
    }

    public List<ResolvedLocation> preview(PlaceSearchRequest request) {
        if (!request.isLocationValid()) throw new LocationException(InputRules.AREA_ERROR);
        boolean gps = request.usesGps();
        List<ResolvedLocation> matches;
        if (demo != null) {
            if (!gps && !demo.hasArea(request.getLocationText())) throw new LocationException(InputRules.NOT_FOUND);
            matches = List.of(new ResolvedLocation(gps ? "GPS selected · Address lookup is disabled in demo mode."
                    : request.getLocationText(), Map.of(), gps));
        } else {
            requireKey();
            matches = geocode(request);
        }
        selections.remember(request, matches);
        return matches;
    }

    public List<String> suggestions(String input) {
        if (!InputRules.validArea(input)) throw new LocationException(InputRules.AREA_ERROR);
        if (demo != null || !autocomplete || input.length() < 3) return List.of();
        requireKey();
        try {
            JsonNode root = places.post().uri("/v1/places:autocomplete")
                    .header("X-Goog-Api-Key", key)
                    .header("X-Goog-FieldMask", "suggestions.placePrediction.text.text")
                    .body(Map.of("input", input, "regionCode", "in"))
                    .retrieve().body(JsonNode.class);
            Set<String> options = new LinkedHashSet<>();
            if (root != null) {
                for (JsonNode suggestion : root.path("suggestions")) {
                    String label = suggestion.at("/placePrediction/text/text").asText("");
                    if (InputRules.validArea(label)) options.add(label);
                }
            }
            return options.stream().limit(5).toList();
        } catch (RestClientException ex) {
            throw LocationException.provider(ex);
        }
    }

    private void requireKey() {
        if (!GooglePlacesApiKey.configured(key)) throw new LocationException(LocationException.CONFIG);
    }

    private List<ResolvedLocation> geocode(PlaceSearchRequest request) {
        boolean gps = request.usesGps();
        JsonNode root;
        try {
            var call = gps
                    ? geocoder.get().uri("/v4/geocode/location/{lat},{lng}", request.getLatitude(), request.getLongitude())
                    : geocoder.get().uri("/v4/geocode/address/{address}?regionCode=in", request.getLocationText());
            root = call.header("X-Goog-Api-Key", key).retrieve().body(JsonNode.class);
        } catch (RestClientException ex) {
            throw LocationException.provider(ex);
        }
        if (root == null || !root.isObject() || root.has("error")
                || (root.has("results") && !root.get("results").isArray())) {
            throw new LocationException(LocationException.UNAVAILABLE);
        }
        Map<String, ResolvedLocation> matches = new LinkedHashMap<>();
        for (JsonNode result : root.path("results")) {
            String address = result.path("formattedAddress").asText("").strip();
            var point = result.path("location");
            if (address.isEmpty() || result.path("partialMatch").asBoolean(false)
                    || !point.path("latitude").isNumber() || !point.path("longitude").isNumber()
                    || !InputRules.coordinates(point.get("latitude").doubleValue(), point.get("longitude").doubleValue())) {
                continue;
            }
            matches.putIfAbsent(address, new ResolvedLocation(address, fields(result), gps));
            if (gps || matches.size() == 10) break;
        }
        if (matches.isEmpty()) {
            throw new LocationException(gps ? "No address was found for this position. Enter an area manually."
                    : InputRules.NOT_FOUND);
        }
        return List.copyOf(matches.values());
    }

    private Map<String, String> fields(JsonNode result) {
        Map<String, String> parts = new HashMap<>();
        for (var part : result.path("addressComponents")) {
            String name = part.path("longText").asText("").strip();
            if (!name.isEmpty()) {
                for (var type : part.path("types")) parts.putIfAbsent(type.asText(), name);
            }
        }
        // Some responses provide postal data only in the structured postal address.
        var postal = result.path("postalAddress");
        for (var entry : Map.of("locality", "locality", "sublocality", "sublocality",
                "administrativeArea", "administrative_area_level_1", "postalCode", "postal_code").entrySet()) {
            String value = postal.path(entry.getKey()).asText("").strip();
            if (!value.isEmpty()) parts.putIfAbsent(entry.getValue(), value);
        }
        Map<String, String> fields = new LinkedHashMap<>();
        add(fields, "Place", parts, "establishment", "point_of_interest", "premise", "landmark");
        add(fields, "Locality", parts, "sublocality_level_1", "sublocality");
        add(fields, "Area", parts, "neighborhood", "sublocality_level_2", "sublocality_level_3");
        add(fields, "Street", parts, "route");
        add(fields, "City", parts, "locality", "postal_town");
        add(fields, "District", parts, "administrative_area_level_3", "administrative_area_level_2");
        add(fields, "State", parts, "administrative_area_level_1");
        add(fields, "PIN code", parts, "postal_code");
        add(fields, "Country", parts, "country");
        return fields;
    }

    private void add(Map<String, String> fields, String label, Map<String, String> parts, String... types) {
        for (String type : types) {
            if (parts.containsKey(type)) {
                fields.put(label, parts.get(type));
                return;
            }
        }
    }
}
