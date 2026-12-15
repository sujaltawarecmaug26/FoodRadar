package com.cdac.service;

import com.cdac.dto.PlaceSearchRequest;
import com.cdac.dto.ResolvedLocation;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;

/** Bind short-lived previews to the exact query or GPS pair in this session. */
@Component
@SessionScope
public class LocationSelections {
    private record Query(String area, Double lat, Double lng) {
        Query(PlaceSearchRequest request) {
            this(request.getLocationText(), request.getLatitude(), request.getLongitude());
        }
    }
    private record Entry(Query query, ResolvedLocation location, Instant expires) {}
    private final LinkedHashMap<String, Entry> entries = new LinkedHashMap<>();

    public synchronized void remember(PlaceSearchRequest request, List<ResolvedLocation> options) {
        Instant now = Instant.now();
        entries.values().removeIf(entry -> !entry.expires().isAfter(now));
        for (var option : options) {
            entries.put(option.getSelection(), new Entry(new Query(request), option, now.plusSeconds(300)));
            if (entries.size() > 24) entries.pollFirstEntry();
        }
    }

    public synchronized ResolvedLocation find(PlaceSearchRequest request) {
        var entry = entries.get(request.getSelection());
        if (entry == null || !entry.expires().isAfter(Instant.now())
                || !entry.query().equals(new Query(request))) return null;
        return entry.location();
    }
}
