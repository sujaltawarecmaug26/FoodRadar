package com.cdac.repository;
import com.cdac.entities.FoodGuide;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface FoodGuideRepository extends JpaRepository<FoodGuide,Long> {
    List<FoodGuide> findByActiveTrueOrderByCreatedAtDesc();
    List<FoodGuide> findByActiveTrueAndTitleContainingIgnoreCaseOrActiveTrueAndAreaContainingIgnoreCase(String title,String area);
}
