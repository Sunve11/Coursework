package com.example.coursework.controller;

import com.example.coursework.dto.RentalDto;
import com.example.coursework.exception.BusinessRuleException;
import com.example.coursework.model.Car;
import com.example.coursework.model.CarStatus;
import com.example.coursework.service.CarService;
import com.example.coursework.service.RentalService;
import com.example.coursework.util.Messages;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Действия клиента: оформление аренды, список своих аренд, отзыв заявки.
 */
@Controller
@RequiredArgsConstructor
public class RentalController {

    private final RentalService rentalService;
    private final CarService carService;
    private final Messages messages;

    @GetMapping("/rentals/new")
    public String rentalForm(@RequestParam Long carId, Model model) {
        Car car = carService.findById(carId);
        if (car.getStatus() != CarStatus.AVAILABLE) {
            throw new BusinessRuleException(messages.get("biz.car.busy"));
        }
        RentalDto rentalDto = new RentalDto();
        rentalDto.setCarId(carId);
        model.addAttribute("rentalDto", rentalDto);
        model.addAttribute("car", car);
        return "rental-form";
    }

    @PostMapping("/rentals")
    public String create(@Valid @ModelAttribute("rentalDto") RentalDto dto,
                         BindingResult result, Authentication authentication, Model model) {
        if (dto.getCarId() == null) {
            return "redirect:/cars";
        }
        if (result.hasErrors()) {
            model.addAttribute("car", carService.findById(dto.getCarId()));
            return "rental-form";
        }
        try {
            rentalService.create(dto, authentication.getName());
        } catch (BusinessRuleException e) {
            model.addAttribute("car", carService.findById(dto.getCarId()));
            model.addAttribute("businessError", e.getMessage());
            return "rental-form";
        }
        return "redirect:/my-rentals?created=true";
    }

    @GetMapping("/my-rentals")
    public String myRentals(Authentication authentication, Model model) {
        model.addAttribute("rentals", rentalService.findByClientUsername(authentication.getName()));
        return "my-rentals";
    }

    @PostMapping("/rentals/{id}/cancel")
    public String cancel(@PathVariable Long id, Authentication authentication) {
        rentalService.cancelByClient(id, authentication.getName());
        return "redirect:/my-rentals?cancelled=true";
    }
}
