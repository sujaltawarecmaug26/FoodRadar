package com.cdac.controller;

import com.cdac.config.SecurityConfig;
import com.cdac.dto.RegisterRequest;
import com.cdac.service.AccountService;
import com.cdac.service.InputRules;
import com.cdac.service.PasswordRules;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class HomeController {
    private final AccountService accounts;

    public HomeController(AccountService accounts) { this.accounts = accounts; }

    @GetMapping("/")
    public String home() { return "home"; }

    @GetMapping("/login")
    public String login(Authentication auth) {
        return auth == null ? "auth/login" : "redirect:" + SecurityConfig.startPage(auth);
    }

    @GetMapping("/register")
    public String register(Model model, Authentication auth) {
        if (auth != null) return "redirect:" + SecurityConfig.startPage(auth);
        model.addAttribute("registerRequest", new RegisterRequest());
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerPost(@Valid @ModelAttribute RegisterRequest request, BindingResult result,
                               Authentication auth) {
        if (auth != null) return "redirect:" + SecurityConfig.startPage(auth);
        if (result.hasErrors()) return "auth/register";
        try {
            accounts.register(request);
            return "redirect:/login?registered";
        } catch (IllegalArgumentException ex) {
            String field = switch (ex.getMessage()) {
                case InputRules.NAME_ERROR -> "name";
                case InputRules.EMAIL_ERROR, InputRules.DUPLICATE -> "email";
                case PasswordRules.MESSAGE -> "password";
                default -> "confirmPassword";
            };
            result.rejectValue(field, "invalid", ex.getMessage());
            return "auth/register";
        }
    }

    @GetMapping("/access-denied")
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String denied() { return "errors/access-denied"; }
}
