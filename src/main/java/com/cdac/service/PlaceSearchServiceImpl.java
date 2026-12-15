package com.cdac.service;

import com.cdac.dto.*;
import com.cdac.entities.SearchHistory;
import com.cdac.repository.SearchHistoryRepository;
import com.cdac.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Qualifier;
import jakarta.validation.Validator;
import org.springframework.core.env.Environment;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.web.client.RestClientException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.util.*;

@Service
@Transactional(readOnly = true)
public class PlaceSearchServiceImpl implements PlaceSearchService {
    private static final String NEARBY_MASK = "places.id,places.displayName,places.formattedAddress,places.location,places.rating,places.userRatingCount,places.priceLevel,places.currentOpeningHours,places.servesVegetarianFood,places.googleMapsUri";
    private static final String TEXT_MASK = NEARBY_MASK;
    private static final String DETAILS_MASK = "id,displayName,formattedAddress,location,rating,userRatingCount,priceLevel,currentOpeningHours,regularOpeningHours,servesVegetarianFood,googleMapsUri,nationalPhoneNumber,websiteUri";
    private final RestClient client;
    private final String apiKey;
    private final SearchHistoryRepository history;
    private final UserRepository users;
    private final DemoPlaceCatalog demo;

    private final LocationService locations;
    private final Validator validator;

    public PlaceSearchServiceImpl(@Qualifier("googlePlacesRestClient") RestClient googlePlacesRestClient,
        LocationService locations, Validator validator,
        Environment environment, SearchHistoryRepository history, UserRepository users,
        ObjectProvider<DemoPlaceCatalog> demo) {
        this.client = googlePlacesRestClient;
        this.locations = locations;
        this.validator = validator;
        this.apiKey = GooglePlacesApiKey.resolve(
                environment.getProperty("google.places.api-key"),
                environment.getProperty("GOOGLE_MAPS_API_KEY"));
        this.history = history;
        this.users = users;
        this.demo = demo.getIfAvailable();
    }

    @Override
    @Transactional
    public SearchResult search(PlaceSearchRequest req, String email) {
        if (!req.isLocationValid()) throw new LocationException(InputRules.AREA_ERROR);
        if (!validator.validate(req).isEmpty()) throw new IllegalStateException("Please check the search filters.");
        ResolvedLocation resolved = locations.resolve(req);
        boolean gpsSearch = req.usesGps();
        int radius = req.getRadiusMeters() == null ? 5000 : req.getRadiusMeters();
        JsonNode root = demo == null ? fetchSearch(req, gpsSearch, radius, resolved.getAddress()) : demo.search(req, gpsSearch);
        List<PlaceResult> results = new ArrayList<>();
        if (root.path("places").isArray()) {
            for (JsonNode node : root.path("places")) {
                PlaceResult p = mapPlace(node);
                if (!PlaceIds.isValid(p.getId())) continue;
                if (gpsSearch) {
                    if (p.getLatitude() == null || p.getLongitude() == null) continue;
                    double distance = distanceKm(req.getLatitude(), req.getLongitude(), p.getLatitude(), p.getLongitude());
                    if (distance * 1000 > radius) continue;
                    p.setDistanceKm(round(distance));
                }
                if (req.getMinRating() != null && (p.getRating() == null || p.getRating() < req.getMinRating())) continue;
                if (req.getPriceLevel() != null && !req.getPriceLevel().isBlank() && !"ANY".equals(req.getPriceLevel())
                        && !req.getPriceLevel().equals(p.getPriceLevel()))
                    continue;
                if (Boolean.TRUE.equals(req.getVegetarianOnly()) && !Boolean.TRUE.equals(p.getServesVegetarianFood()))
                    continue;
                results.add(p);
            }
        }
        if (gpsSearch) results.sort(Comparator.comparing(PlaceResult::getDistanceKm));
        users.findByEmailIgnoreCase(email).ifPresent(user -> {
            SearchHistory h = new SearchHistory();
            h.setUser(user);
            h.setLocationLabel(gpsSearch ? "Current location" : req.getLocationText().strip());
            h.setRadiusMeters(gpsSearch ? radius : null);
            h.setSearchKeyword(req.getKeyword());
            h.setPriceFilter(req.getPriceLevel());
            h.setRatingFilter(req.getMinRating());
            history.save(h);
        });
        return new SearchResult(resolved, results);
    }

    private JsonNode fetchSearch(PlaceSearchRequest req, boolean gpsSearch, int radius, String address) {
        if (!GooglePlacesApiKey.configured(apiKey)) throw new LocationException(LocationException.CONFIG);
        JsonNode root;
        try {
            if (!gpsSearch || (req.getKeyword() != null && !req.getKeyword().isBlank())) {
                String q = gpsSearch ? req.getKeyword().strip() : buildTextQuery(req, address);
                Map<String, Object> textBody = new HashMap<>();
                textBody.put("textQuery", q);
                textBody.put("pageSize", 20);
                if (gpsSearch) {
                    textBody.put("locationBias",
                            Map.of("circle",
                                    Map.of("center",
                                            Map.of("latitude", req.getLatitude(), "longitude", req.getLongitude()),
                                            "radius", radius)));
                }
                root = client.post().uri("/v1/places:searchText").header("X-Goog-Api-Key", apiKey)
                        .header("X-Goog-FieldMask", TEXT_MASK).body(textBody).retrieve().body(JsonNode.class);
            } else {
                Map<String, Object> circle = Map.of("center",
                        Map.of("latitude", req.getLatitude(), "longitude", req.getLongitude()), "radius",
                        radius);
                Map<String, Object> body = new HashMap<>();
                body.put("includedTypes", List.of("restaurant", "cafe"));
                body.put("maxResultCount", 20);
                body.put("rankPreference", "DISTANCE");
                body.put("locationRestriction", Map.of("circle", circle));
                root = client.post().uri("/v1/places:searchNearby").header("X-Goog-Api-Key", apiKey)
                        .header("X-Goog-FieldMask", NEARBY_MASK).body(body).retrieve().body(JsonNode.class);
            }
        } catch (RestClientException ex) {
            throw LocationException.provider(ex);
        }
        if (root == null || !root.isObject() || root.has("error") || (root.has("places") && !root.get("places").isArray())) {
            throw new LocationException(LocationException.UNAVAILABLE);
        }
        return root;
    }

    @Override
    public PlaceDetails details(String placeId) {
        if (!PlaceIds.isValid(placeId)) throw new IllegalStateException("Invalid place ID.");
        JsonNode node = demo == null ? fetchDetails(placeId) : demo.details(placeId);
        if (node == null || !PlaceIds.isValid(text(node, "id"))) {
            throw new IllegalStateException("No details are available for this place.");
        }
        PlaceDetails details = new PlaceDetails();
        details.setPlace(mapPlace(node));
        details.setPhone(text(node, "nationalPhoneNumber"));
        details.setWebsite(webUrl(text(node, "websiteUri")));
        var descriptions = new ArrayList<String>();
        node.path("regularOpeningHours").path("weekdayDescriptions").forEach(day -> descriptions.add(day.asText()));
        details.setWeekdayDescriptions(descriptions);
        return details;
    }

    private JsonNode fetchDetails(String placeId) {
        if (!GooglePlacesApiKey.configured(apiKey)) throw new LocationException(LocationException.CONFIG);
        try {
            return client.get().uri("/v1/places/{id}", placeId).header("X-Goog-Api-Key", apiKey)
                    .header("X-Goog-FieldMask", DETAILS_MASK).retrieve().body(JsonNode.class);
        } catch (RestClientException ex) {
            throw LocationException.provider(ex);
        }
    }

    private String webUrl(String value) {
        if (value == null) return null;
        try {
            var uri = java.net.URI.create(value);
            return uri.getHost() != null && ("https".equalsIgnoreCase(uri.getScheme())
                    || "http".equalsIgnoreCase(uri.getScheme())) ? uri.toASCIIString() : null;
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private String buildTextQuery(PlaceSearchRequest req, String location) {
        String keyword = (req.getKeyword() == null || req.getKeyword().isBlank()) ? "restaurants" : req.getKeyword();

        return keyword + " near " + location;
    }

    private PlaceResult mapPlace(JsonNode n) {
        PlaceResult p = new PlaceResult();
        p.setId(text(n, "id"));
        p.setName(text(n.path("displayName"), "text"));
        p.setAddress(text(n, "formattedAddress"));
        p.setGoogleMapsUri(webUrl(text(n, "googleMapsUri")));
        p.setRating(number(n, "rating"));
        p.setUserRatingCount(integer(n, "userRatingCount"));
        p.setPriceLevel(text(n, "priceLevel"));
        p.setServesVegetarianFood(n.has("servesVegetarianFood") ? n.path("servesVegetarianFood").asBoolean() : null);
        JsonNode loc = n.path("location");
        p.setLatitude(number(loc, "latitude"));
        p.setLongitude(number(loc, "longitude"));
        JsonNode opening = n.path("currentOpeningHours").path("openNow");
        p.setOpenNow(opening.isMissingNode() ? "UNKNOWN" : opening.asBoolean() ? "OPEN" : "CLOSED");
        return p;
    }

    private String text(JsonNode n, String f) {
        return n.path(f).isMissingNode() || n.path(f).isNull() ? null : n.path(f).asText();
    }

    private Double number(JsonNode n, String f) {
        return n.path(f).isNumber() ? n.path(f).asDouble() : null;
    }

    private Integer integer(JsonNode n, String f) {
        return n.path(f).isNumber() ? n.path(f).asInt() : null;
    }

    private double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        double r = 6371, dLat = Math.toRadians(lat2 - lat1), dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2)) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return r * 2 * Math.asin(Math.sqrt(Math.min(1, a)));
    }

    private double round(double v) {
        return Math.round(v * 10.0) / 10.0;
    }
}
