package com.example.coursework.controller;

import com.example.coursework.service.CarService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Каталог автомобилей с поиском (доступен без авторизации).
 */
@Controller
@RequiredArgsConstructor
public class CarController {

    private final CarService carService;

    @GetMapping("/cars")
    public String cars(@RequestParam(name = "q", required = false) String query, Model model) {
        model.addAttribute("query", query);
        model.addAttribute("cars", carService.search(query));
        model.addAttribute("busyCarIds", carService.busyCarIdsToday());
        return "cars";
    }
}
