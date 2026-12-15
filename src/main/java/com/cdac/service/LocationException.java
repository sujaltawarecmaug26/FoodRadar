package com.cdac.service;

import com.cdac.dto.ResolvedLocation;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import java.util.List;

public class LocationException extends IllegalStateException {
    public static final String UNAVAILABLE = "The location service is temporarily unavailable. Please try again.";
    public static final String CONFIG = "The location service is not configured for this request. Please contact the administrator.";
    public static final String QUOTA = "The location service has reached its request limit. Please try again later.";
    private final List<ResolvedLocation> choices;

    public LocationException(String message) {
        super(message);
        choices = List.of();
    }

    public LocationException(List<ResolvedLocation> choices) {
        super("We found several matches. Choose the correct location.");
        this.choices = choices;
    }

    public List<ResolvedLocation> getChoices() { return choices; }

    public static LocationException provider(RestClientException failure) {
        if (failure instanceof RestClientResponseException response) {
            return new LocationException(switch (response.getStatusCode().value()) {
                case 429 -> QUOTA;
                case 401, 403 -> CONFIG;
                default -> UNAVAILABLE;
            });
        }
        return new LocationException(UNAVAILABLE);
    }
}
