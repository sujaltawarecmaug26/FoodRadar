package com.cdac.controller;

import com.cdac.entities.Role;
import com.cdac.repository.SearchHistoryRepository;
import com.cdac.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final UserRepository users; private final SearchHistoryRepository history;
    public AdminController(UserRepository u,SearchHistoryRepository h){users=u;history=h;}
    @GetMapping("/dashboard") public String dashboard(Model model){
        model.addAttribute("totalUsers",users.count());
        model.addAttribute("activeUsers",users.findAll().stream().filter(u->u.isActive()&&u.getRole()==Role.USER).count());
        model.addAttribute("inactiveUsers",users.findAll().stream().filter(u->!u.isActive()).count());
        model.addAttribute("searchCount",history.count());
        return "admin/dashboard";
    }
    @GetMapping("/users") public String userList(@RequestParam(required=false) String q,Model model){
        var all=users.findAll().stream().filter(u->q==null||q.isBlank()||u.getName().toLowerCase().contains(q.toLowerCase())||u.getEmail().toLowerCase().contains(q.toLowerCase())).toList();
        model.addAttribute("users",all);model.addAttribute("q",q);return "admin/users";
    }
    @PostMapping("/users/{id}/toggle") public String toggle(@PathVariable Long id,RedirectAttributes redirect){
        var user=users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
        if(user.getRole()==Role.ADMIN){redirect.addFlashAttribute("error","Admin account status cannot be changed here.");}
        else {user.setActive(!user.isActive());users.save(user);redirect.addFlashAttribute("success","User status updated.");}
        return "redirect:/admin/users";
    }
}
