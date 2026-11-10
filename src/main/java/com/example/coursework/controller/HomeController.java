package com.example.coursework.controller;

import com.example.coursework.model.CarStatus;
import com.example.coursework.service.CarService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Главная страница и страница «доступ запрещён».
 */
@Controller
@RequiredArgsConstructor
public class HomeController {

    private final CarService carService;

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("availableCars", carService.findByStatus(CarStatus.AVAILABLE));
        model.addAttribute("totalCars", carService.count());
        model.addAttribute("busyCarIds", carService.busyCarIdsToday());
        return "index";
    }

    @GetMapping("/403")
    public String forbidden() {
        return "error/403";
    }
}
