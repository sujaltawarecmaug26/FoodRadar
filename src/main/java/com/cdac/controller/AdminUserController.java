package com.cdac.controller;

import com.cdac.dto.AdminUserForm;
import com.cdac.entities.Role;
import com.cdac.entities.User;
import com.cdac.repository.UserRepository;
import com.cdac.service.PasswordRules;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Locale;

@Controller
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class AdminUserController {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("userForm", new AdminUserForm());
        return "admin/user-form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("userForm") AdminUserForm form, BindingResult errors,
                         RedirectAttributes redirect) {
        if (!PasswordRules.valid(form.getPassword())) rejectPassword(errors);
        if (errors.hasErrors() || !save(new User(), form, errors)) return "admin/user-form";
        redirect.addFlashAttribute("success", "User account created.");
        return "redirect:/admin/users";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        User user = findUser(id);
        AdminUserForm form = new AdminUserForm();
        form.setName(user.getName());
        form.setEmail(user.getEmail());
        form.setRole(user.getRole());
        form.setActive(user.isActive());
        model.addAttribute("userForm", form);
        model.addAttribute("userId", id);
        return "admin/user-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("userForm") AdminUserForm form,
                         BindingResult errors, Model model, RedirectAttributes redirect) {
        User user = findUser(id);
        model.addAttribute("userId", id);
        if (form.getPassword() != null && !form.getPassword().isEmpty() && !PasswordRules.valid(form.getPassword())) {
            rejectPassword(errors);
        }
        if (user.getRole() == Role.ADMIN && form.getRole() != Role.ADMIN) {
            errors.rejectValue("role", "adminRole", "Existing administrator accounts must keep their role.");
        }
        if (user.getRole() == Role.ADMIN && user.isActive() && !form.isActive()) {
            errors.rejectValue("active", "adminActive", "An active administrator account cannot be disabled.");
        }
        if (errors.hasErrors() || !save(user, form, errors)) return "admin/user-form";
        redirect.addFlashAttribute("success", "User account updated.");
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        User user = findUser(id);
        if (user.getRole() == Role.ADMIN) {
            redirect.addFlashAttribute("error", "Administrator accounts cannot be deleted here.");
        } else {
            users.delete(user);
            redirect.addFlashAttribute("success", "User account deleted.");
        }
        return "redirect:/admin/users";
    }

    private User findUser(Long id) {
        return users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
    }

    private boolean save(User user, AdminUserForm form, BindingResult errors) {
        String email = form.getEmail().strip().toLowerCase(Locale.ROOT);
        if (users.findByEmailIgnoreCase(email).filter(existing -> !existing.getId().equals(user.getId())).isPresent()) {
            errors.rejectValue("email", "duplicate", "Email is already registered.");
            return false;
        }
        user.setName(form.getName().strip());
        user.setEmail(email);
        user.setRole(form.getRole());
        user.setActive(form.isActive());
        if (form.getPassword() != null && !form.getPassword().isEmpty()) {
            user.setPasswordHash(encoder.encode(form.getPassword()));
        }
        try {
            users.saveAndFlush(user);
            return true;
        } catch (DataIntegrityViolationException ex) {
            if (!users.existsByEmailIgnoreCase(email)) throw ex;
            errors.rejectValue("email", "duplicate", "Email is already registered.");
            return false;
        }
    }

    private void rejectPassword(BindingResult errors) {
        errors.rejectValue("password", "length", PasswordRules.MESSAGE);
    }
}
