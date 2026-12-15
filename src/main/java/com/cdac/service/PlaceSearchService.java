package com.cdac.service;

import java.util.List;
import com.cdac.dto.PlaceDetails;
import com.cdac.dto.PlaceResult;
import com.cdac.dto.ResolvedLocation;
import com.cdac.dto.PlaceSearchRequest;

public interface PlaceSearchService {
	record SearchResult(ResolvedLocation location, List<PlaceResult> places) {}
    SearchResult search(PlaceSearchRequest request, String email);
	PlaceDetails details(String placeId);
}
