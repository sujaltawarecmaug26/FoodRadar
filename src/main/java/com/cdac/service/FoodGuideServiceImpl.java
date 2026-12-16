package com.cdac.service;
import com.cdac.dto.FoodGuideForm;
import com.cdac.entities.FoodGuide;
import com.cdac.repository.FoodGuideRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class FoodGuideServiceImpl implements FoodGuideService {
    private final FoodGuideRepository guideRepo;
    @Override public List<FoodGuide> findForUsers(String keyword){
        if(keyword==null || keyword.isBlank()) return guideRepo.findByActiveTrueOrderByCreatedAtDesc();
        return guideRepo.findByActiveTrueAndTitleContainingIgnoreCaseOrActiveTrueAndAreaContainingIgnoreCase(keyword.trim(),keyword.trim());
    }
    @Override public List<FoodGuide> findAll(){return guideRepo.findAll();}
    @Override public FoodGuide findById(Long id){return guideRepo.findById(id).orElseThrow(()->new IllegalArgumentException("Food guide not found."));}
    @Override @Transactional public FoodGuide save(FoodGuideForm form){FoodGuide g=new FoodGuide();copy(form,g);return guideRepo.save(g);}
    @Override @Transactional public FoodGuide update(Long id,FoodGuideForm form){FoodGuide g=findById(id);copy(form,g);return guideRepo.save(g);}
    @Override @Transactional public void delete(Long id){guideRepo.delete(findById(id));}
    private void copy(FoodGuideForm f,FoodGuide g){g.setTitle(f.getTitle().trim());g.setArea(f.getArea().trim());g.setCategory(f.getCategory().trim());g.setDescription(f.getDescription().trim());g.setActive(f.isActive());}
}
