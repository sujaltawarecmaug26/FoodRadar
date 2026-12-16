package com.cdac.repository;
import com.cdac.entities.Favourite;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface FavouriteRepository extends JpaRepository<Favourite,Long> {
    List<Favourite> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<Favourite> findByIdAndUserId(Long id, Long userId);
    boolean existsByUserIdAndGooglePlaceId(Long userId, String placeId);
}
