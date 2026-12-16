package com.cdac.service;
import com.cdac.dto.FoodGuideForm;
import com.cdac.entities.FoodGuide;
import java.util.List;
public interface FoodGuideService {
    List<FoodGuide> findForUsers(String keyword);
    List<FoodGuide> findAll();
    FoodGuide findById(Long id);
    FoodGuide save(FoodGuideForm form);
    FoodGuide update(Long id, FoodGuideForm form);
    void delete(Long id);
}
