package com.example.coursework.controller;

import com.example.coursework.model.Role;
import com.example.coursework.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Панель администратора: управление пользователями и их ролями.
 * Доступ ограничен в SecurityConfig (/admin/**).
 */
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;

    @GetMapping("/users")
    public String users(Authentication authentication, Model model) {
        model.addAttribute("users", userService.findAll());
        model.addAttribute("currentUsername", authentication.getName());
        return "admin/users";
    }

    @PostMapping("/users/{id}/role")
    public String changeRole(@PathVariable Long id, @RequestParam Role role, Authentication authentication) {
        userService.changeRole(id, role, authentication.getName());
        return "redirect:/admin/users?updated=true";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, Authentication authentication) {
        userService.delete(id, authentication.getName());
        return "redirect:/admin/users?deleted=true";
    }
}
