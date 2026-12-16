package com.cdac.dto;
import com.cdac.entities.FoodGuide;
import java.time.LocalDateTime;
public record FoodGuideResponse(Long id, String title, String area, String category, String description, boolean active, LocalDateTime createdAt) {
    public static FoodGuideResponse from(FoodGuide g){ return new FoodGuideResponse(g.getId(),g.getTitle(),g.getArea(),g.getCategory(),g.getDescription(),g.isActive(),g.getCreatedAt()); }
}
