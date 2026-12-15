package com.cdac.service;

import java.util.List;
import com.cdac.entities.Favourite;

public interface FavouriteService {
	List<Favourite> list(String email);
	void add(String email, String placeId, String placeName);
	void remove(String email, Long id);
}
