package com.cdac.controller;

import com.cdac.dto.PlaceSearchRequest;
import com.cdac.service.FavouriteService;
import com.cdac.service.InputRules;
import com.cdac.service.LocationService;
import com.cdac.service.LocationException;
import org.springframework.http.ResponseEntity;
import java.util.Map;
import com.cdac.service.PlaceSearchService;
import com.cdac.service.SearchHistoryService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Controller
@RequestMapping("/user")
public class UserController {
    private final PlaceSearchService places; private final FavouriteService favourites; private final SearchHistoryService history;
    private final LocationService locations;
    public UserController(PlaceSearchService p, FavouriteService f, SearchHistoryService h, LocationService locations) {
        places=p;
        favourites=f;
        history=h;
        this.locations=locations;
    }

    @PostMapping("/location/resolve")
    @ResponseBody
    public ResponseEntity<?> resolve(@Valid @ModelAttribute PlaceSearchRequest request, BindingResult result) {
        if (result.hasErrors()) return ResponseEntity.badRequest().body(Map.of("error", InputRules.AREA_ERROR));
        try {
            return ResponseEntity.ok(Map.of("matches", locations.preview(request)));
        } catch (LocationException ex) {
            return lookupError(ex);
        }
    }

    @PostMapping("/location/suggest")
    @ResponseBody
    public ResponseEntity<?> suggest(@RequestParam(defaultValue="") String locationText) {
        try {
            return ResponseEntity.ok(Map.of("suggestions", locations.suggestions(InputRules.normalize(locationText))));
        } catch (LocationException ex) {
            return lookupError(ex);
        }
    }

    private ResponseEntity<?> lookupError(LocationException ex) {
        int status = switch (ex.getMessage()) {
            case InputRules.AREA_ERROR -> 400;
            case InputRules.NOT_FOUND -> 404;
            case LocationException.QUOTA -> 429;
            default -> 503;
        };
        return ResponseEntity.status(status).body(Map.of("error", ex.getMessage()));
    }

    @GetMapping("/search") public String search(Model model){
        if(!model.containsAttribute("request")) model.addAttribute("request",new PlaceSearchRequest());
        return "user/search";
    }
    @PostMapping("/places/search") public String searchPlaces(@Valid @ModelAttribute("request") PlaceSearchRequest request,
            BindingResult result, Authentication auth, Model model){
        if (result.hasErrors()) {
            if (result.hasFieldErrors("locationValid") || result.hasFieldErrors("locationText")
                    || result.hasFieldErrors("latitude") || result.hasFieldErrors("longitude")) {
                model.addAttribute("locationError", InputRules.AREA_ERROR);
            } else {
                model.addAttribute("error", "Check your keyword, rating, price and radius, then try again.");
            }
            return "user/search";
        }
        try {
            var results = places.search(request, auth.getName());
            model.addAttribute("places", results.places());
            model.addAttribute("resolved", results.location());
            model.addAttribute("resultCount", results.places().size());
            return "user/results";
        } catch (LocationException ex) {
            model.addAttribute("locationError", ex.getMessage());
            model.addAttribute("choices", ex.getChoices());
            return "user/search";
        } catch (IllegalStateException ex) {
            model.addAttribute("error", "Please check your search and try again.");
            return "user/search";
        }
    }
    @GetMapping("/places/{placeId}") public String details(@PathVariable String placeId,Model model){
        try {model.addAttribute("details",places.details(placeId));return "user/place-details";}
        catch(IllegalStateException ex){model.addAttribute("error",ex.getMessage());return "errors/provider-error";}
    }
    @PostMapping("/favourites") public String addFavourite(@RequestParam String placeId,@RequestParam(required=false) String placeName,
            Authentication auth,RedirectAttributes redirect){
        try {
            favourites.add(auth.getName(), placeId, placeName);
            redirect.addFlashAttribute("success", "Saved to your favourites.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/user/favourites";
    }
    @GetMapping("/history") public String myHistory(Authentication auth,Model model){model.addAttribute("history",history.findMyHistory(auth.getName()));return "user/history";}
    @GetMapping("/favourites") public String favourites(Authentication auth,Model model){model.addAttribute("favourites",favourites.list(auth.getName()));return "user/favourites";}
    @PostMapping("/favourites/{id}/delete") public String deleteFavourite(@PathVariable Long id,Authentication auth,RedirectAttributes redirect){
        favourites.remove(auth.getName(),id);redirect.addFlashAttribute("success","Favourite removed.");return "redirect:/user/favourites";
    }
}
