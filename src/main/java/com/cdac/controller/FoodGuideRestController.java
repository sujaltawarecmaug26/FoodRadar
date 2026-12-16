package com.cdac.controller;
import com.cdac.dto.FoodGuideForm;
import com.cdac.dto.FoodGuideResponse;
import com.cdac.service.FoodGuideService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/guides")
@RequiredArgsConstructor
public class FoodGuideRestController {
    private final FoodGuideService guideService;
    @GetMapping public List<FoodGuideResponse> list(){return guideService.findForUsers(null).stream().map(FoodGuideResponse::from).toList();}
    @GetMapping("/{id}") public FoodGuideResponse get(@PathVariable Long id, Authentication auth) {
        var guide = guideService.findById(id);
        boolean admin = auth.getAuthorities().stream().anyMatch(role -> role.getAuthority().equals("ROLE_ADMIN"));
        if (!guide.isActive() && !admin) throw new IllegalArgumentException("Food guide not found.");
        return FoodGuideResponse.from(guide);
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public FoodGuideResponse create(@Valid @RequestBody FoodGuideForm form){return FoodGuideResponse.from(guideService.save(form));}
    @PutMapping("/{id}") public FoodGuideResponse update(@PathVariable Long id,@Valid @RequestBody FoodGuideForm form){return FoodGuideResponse.from(guideService.update(id,form));}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){guideService.delete(id);}
}
