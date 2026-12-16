package com.cdac.controller;
import com.cdac.dto.FoodGuideForm;
import com.cdac.service.FoodGuideService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class FoodGuideController {
    private final FoodGuideService guideService;
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(org.springframework.http.HttpStatus.NOT_FOUND)
    public String missingGuide() { return "errors/not-found"; }
    @GetMapping({"/guides", "/user/guides"}) public String guides(@RequestParam(required=false) String q,Model model){model.addAttribute("guides",guideService.findForUsers(q));model.addAttribute("q",q);return "user/guides";}
    @GetMapping("/admin/guides") public String list(Model model){model.addAttribute("guides",guideService.findAll());return "admin/guides";}
    @GetMapping("/admin/guides/new") public String createForm(Model model){model.addAttribute("guideForm",new FoodGuideForm());model.addAttribute("pageTitle","Add food guide");return "admin/guide-form";}
    @PostMapping("/admin/guides") public String create(@Valid @ModelAttribute("guideForm") FoodGuideForm form,BindingResult result,Model model,RedirectAttributes redirect){
        if(result.hasErrors()){model.addAttribute("pageTitle","Add food guide");return "admin/guide-form";}guideService.save(form);redirect.addFlashAttribute("success","Food guide created.");return "redirect:/admin/guides";
    }
    @GetMapping("/admin/guides/{id}/edit") public String editForm(@PathVariable Long id,Model model){var g=guideService.findById(id);FoodGuideForm f=new FoodGuideForm();f.setTitle(g.getTitle());f.setArea(g.getArea());f.setCategory(g.getCategory());f.setDescription(g.getDescription());f.setActive(g.isActive());model.addAttribute("guideForm",f);model.addAttribute("guideId",id);model.addAttribute("pageTitle","Edit food guide");return "admin/guide-form";}
    @PostMapping("/admin/guides/{id}") public String update(@PathVariable Long id,@Valid @ModelAttribute("guideForm") FoodGuideForm form,BindingResult result,Model model,RedirectAttributes redirect){
        if(result.hasErrors()){model.addAttribute("guideId",id);model.addAttribute("pageTitle","Edit food guide");return "admin/guide-form";}guideService.update(id,form);redirect.addFlashAttribute("success","Food guide updated.");return "redirect:/admin/guides";
    }
    @PostMapping("/admin/guides/{id}/delete") public String delete(@PathVariable Long id,RedirectAttributes redirect){guideService.delete(id);redirect.addFlashAttribute("success","Food guide deleted.");return "redirect:/admin/guides";}
}
