package com.example.coursework.controller;

import com.example.coursework.dto.RegistrationDto;
import com.example.coursework.service.UserService;
import com.example.coursework.service.VerificationService;
import com.example.coursework.util.Messages;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Objects;

/**
 * Вход в систему и самостоятельная регистрация клиентов.
 */
@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final Messages messages;
    private final VerificationService verificationService;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    /** Переход по ссылке из письма: включает учётную запись. */
    @GetMapping("/verify")
    public String verify(@RequestParam(value = "token", required = false) String token) {
        boolean ok = verificationService.verify(token);
        return "redirect:/login?" + (ok ? "verified=true" : "verify-failed=true");
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registrationDto", new RegistrationDto());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registrationDto") RegistrationDto dto,
                           BindingResult result) {
        // Email храним в нижнем регистре
        if (dto.getEmail() != null) {
            dto.setEmail(dto.getEmail().trim().toLowerCase());
        }
        if (!Objects.equals(dto.getPassword(), dto.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "Diff.passwords", messages.get("biz.passwords.different"));
        }
        if (userService.existsByUsername(dto.getUsername())) {
            result.rejectValue("username", "Dup.username", messages.get("biz.username.taken"));
        }
        if (userService.existsByEmail(dto.getEmail())) {
            result.rejectValue("email", "Dup.email", messages.get("biz.email.taken"));
        }
        if (result.hasErrors()) {
            return "register";
        }
        userService.register(dto);
        return "redirect:/login?registered=true";
    }
}
