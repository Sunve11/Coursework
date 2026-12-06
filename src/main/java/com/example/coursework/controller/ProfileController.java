package com.example.coursework.controller;

import com.example.coursework.dto.EmailUpdateDto;
import com.example.coursework.dto.PasswordChangeDto;
import com.example.coursework.dto.PhoneUpdateDto;
import com.example.coursework.exception.BusinessRuleException;
import com.example.coursework.model.RentalStatus;
import com.example.coursework.model.User;
import com.example.coursework.repository.RentalRepository;
import com.example.coursework.service.UserService;
import com.example.coursework.util.Messages;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;
import java.util.Objects;

/**
 * Личный кабинет: профиль, статистика аренд, смена email, пароля и телефона.
 * Доступен всем трём ролям (SecurityConfig: /profile/**).
 */
@Controller
@RequiredArgsConstructor
public class ProfileController {

    private final UserService userService;
    private final RentalRepository rentalRepository;
    private final Messages messages;

    @GetMapping("/profile")
    public String profile(Authentication authentication, Model model) {
        fillProfileData(authentication, model);
        return "profile";
    }

    @PostMapping("/profile/email")
    public String updateEmail(@Valid @ModelAttribute("emailUpdateDto") EmailUpdateDto dto,
                              BindingResult result, Authentication authentication, Model model) {
        User user = userService.getByUsername(authentication.getName());
        if (result.hasErrors()) {
            fillProfileData(authentication, model);
            return "profile";
        }
        try {
            userService.updateEmail(user.getId(), dto.getEmail());
        } catch (BusinessRuleException e) {
            result.rejectValue("email", "Dup.email", e.getMessage());
            fillProfileData(authentication, model);
            return "profile";
        }
        return "redirect:/profile?emailSaved=true";
    }

    @PostMapping("/profile/password")
    public String updatePassword(@Valid @ModelAttribute("passwordChangeDto") PasswordChangeDto dto,
                                 BindingResult result, Authentication authentication, Model model) {
        User user = userService.getByUsername(authentication.getName());
        if (!Objects.equals(dto.getNewPassword(), dto.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "Diff.passwords", messages.get("biz.passwords.different"));
        }
        if (result.hasErrors()) {
            fillProfileData(authentication, model);
            return "profile";
        }
        try {
            userService.changePassword(user.getId(), dto.getOldPassword(), dto.getNewPassword());
        } catch (BusinessRuleException e) {
            result.rejectValue("oldPassword", "Wrong.old", e.getMessage());
            fillProfileData(authentication, model);
            return "profile";
        }
        return "redirect:/profile?passwordSaved=true";
    }

    @PostMapping("/profile/phone")
    public String updatePhone(@Valid @ModelAttribute("phoneUpdateDto") PhoneUpdateDto dto,
                              BindingResult result, Authentication authentication, Model model) {
        User user = userService.getByUsername(authentication.getName());
        if (result.hasErrors()) {
            fillProfileData(authentication, model);
            return "profile";
        }
        userService.updatePhone(user.getId(), dto.getPhone());
        return "redirect:/profile?phoneSaved=true";
    }

    /** Профиль, статистика и ОБЕ формы (пустые, если не привязаны к POST) —
     * без этого второй формы на повторном рендере не хватит объекта, и
     * #fields.hasErrors в другой форме упадёт. */
    private void fillProfileData(Authentication authentication, Model model) {
        User user = userService.getByUsername(authentication.getName());
        Long clientId = user.getId();
        model.addAttribute("user", user);
        model.addAttribute("totalRentals", rentalRepository.countByClientId(clientId));
        model.addAttribute("activeRentals", rentalRepository.countByClientIdAndStatus(clientId, RentalStatus.ACTIVE));
        model.addAttribute("spentTotal", rentalRepository.sumSpentByClient(clientId,
                List.of(RentalStatus.ACTIVE, RentalStatus.COMPLETED)));
        model.addAttribute("managerPhone", userService.getManagerPhone().orElse(null));
        if (!model.containsAttribute("emailUpdateDto")) {
            model.addAttribute("emailUpdateDto", new EmailUpdateDto());
        }
        if (!model.containsAttribute("passwordChangeDto")) {
            model.addAttribute("passwordChangeDto", new PasswordChangeDto());
        }
        if (!model.containsAttribute("phoneUpdateDto")) {
            model.addAttribute("phoneUpdateDto", new PhoneUpdateDto());
        }
    }
}
