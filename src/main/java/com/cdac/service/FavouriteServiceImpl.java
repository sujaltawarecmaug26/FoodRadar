package com.cdac.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import com.cdac.entities.Favourite;
import com.cdac.repository.FavouriteRepository;
import com.cdac.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class FavouriteServiceImpl implements FavouriteService {
	// dependencies
	private final FavouriteRepository favouriteRepo;
	private final UserRepository userRepo;

	@Override
	public List<Favourite> list(String email) {
		var user = userRepo.findByEmailIgnoreCase(email).orElseThrow();
		return favouriteRepo.findByUserIdOrderByCreatedAtDesc(user.getId());
	}

	@Override
	@Transactional
	public void add(String email, String placeId, String placeName) {
        if (!PlaceIds.isValid(placeId) || (placeName != null && placeName.length() > 200)) {
            throw new IllegalArgumentException("This place could not be saved because its ID or name is invalid.");
        }
        // Serialize saves for this account so rapid clicks cannot create duplicates.
        var user = userRepo.findForUpdateByEmailIgnoreCase(email).orElseThrow();
		if (!favouriteRepo.existsByUserIdAndGooglePlaceId(user.getId(), placeId)) {
			Favourite favourite = new Favourite();
			favourite.setUser(user);
			favourite.setGooglePlaceId(placeId);
			favourite.setPlaceName(placeName);
			favouriteRepo.save(favourite);
		}
	}

	@Override
	@Transactional
	public void remove(String email, Long id) {
		var user = userRepo.findByEmailIgnoreCase(email).orElseThrow();
		var favourite = favouriteRepo.findByIdAndUserId(id, user.getId()).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Favourite not found"));
		favouriteRepo.delete(favourite);
	}
}
