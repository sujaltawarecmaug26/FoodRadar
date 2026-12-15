package com.cdac.controller;

import com.cdac.service.CustomUserDetailsService.AccountPrincipal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice(annotations = org.springframework.stereotype.Controller.class)
public class GlobalModelAdvice {
    @Value("${app.demo-places:false}")
    private boolean demoPlaces;

    @ModelAttribute("currentUserName")
    public String currentUserName(Authentication auth) {
        return auth != null && auth.getPrincipal() instanceof AccountPrincipal person
                ? person.getDisplayName() : null;
    }

    @ModelAttribute("currentRole")
    public String currentRole(Authentication auth) {
        if (auth == null) return null;
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")) ? "ADMIN" : "USER";
    }

    @ModelAttribute("demoMode")
    public boolean demoMode() {
        return demoPlaces;
    }
}
