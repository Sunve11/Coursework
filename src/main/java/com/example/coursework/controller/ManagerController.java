package com.example.coursework.controller;

import com.example.coursework.dto.CarDto;
import com.example.coursework.dto.RepairRequestDto;
import com.example.coursework.exception.BusinessRuleException;
import com.example.coursework.model.Car;
import com.example.coursework.model.CarPhoto;
import com.example.coursework.model.CarStatus;
import com.example.coursework.service.CarService;
import com.example.coursework.service.RentalService;
import com.example.coursework.service.RepairRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.stream.Collectors;

/**
 * Панель менеджера: управление автопарком, подтверждение и закрытие
 * аренд, заявки на ремонт. Доступ ограничен в SecurityConfig (/manager/**).
 */
@Controller
@RequestMapping("/manager")
@RequiredArgsConstructor
public class ManagerController {

    private final CarService carService;
    private final RentalService rentalService;
    private final RepairRequestService repairRequestService;

    // ---------- Автопарк ----------

    @GetMapping("/cars")
    public String cars(Model model) {
        model.addAttribute("cars", carService.findAll());
        return "manager/cars";
    }

    @GetMapping("/cars/new")
    public String newCarForm(Model model) {
        model.addAttribute("carDto", new CarDto());
        return "manager/car-form";
    }

    @PostMapping("/cars")
    public String createCar(@Valid @ModelAttribute("carDto") CarDto dto, BindingResult result) {
        if (result.hasErrors()) {
            return "manager/car-form";
        }
        try {
            carService.create(dto);
        } catch (BusinessRuleException e) {
            result.rejectValue("licensePlate", "plate.duplicate", e.getMessage());
            return "manager/car-form";
        }
        return "redirect:/manager/cars?saved=true";
    }

    @GetMapping("/cars/{id}/edit")
    public String editCarForm(@PathVariable Long id, Model model) {
        model.addAttribute("carDto", toDto(carService.findById(id)));
        return "manager/car-form";
    }

    @PostMapping("/cars/{id}")
    public String updateCar(@PathVariable Long id,
                            @Valid @ModelAttribute("carDto") CarDto dto, BindingResult result) {
        if (result.hasErrors()) {
            return "manager/car-form";
        }
        try {
            carService.update(id, dto);
        } catch (BusinessRuleException e) {
            result.rejectValue("licensePlate", "plate.duplicate", e.getMessage());
            return "manager/car-form";
        }
        return "redirect:/manager/cars?saved=true";
    }

    @PostMapping("/cars/{id}/delete")
    public String deleteCar(@PathVariable Long id) {
        carService.delete(id);
        return "redirect:/manager/cars?deleted=true";
    }

    private static CarDto toDto(Car car) {
        CarDto dto = new CarDto();
        dto.setId(car.getId());
        dto.setBrand(car.getBrand());
        dto.setModel(car.getModel());
        dto.setLicensePlate(car.getLicensePlate());
        dto.setPricePerDay(car.getPricePerDay());
        dto.setPhotoUrl(car.getPhotoUrl());
        dto.setEngineVolume(car.getEngineVolume());
        dto.setDriveType(car.getDriveType());
        dto.setTransmission(car.getTransmission());
        dto.setFuelType(car.getFuelType());
        dto.setExtraPhotoUrls(car.getPhotos().stream()
                .map(CarPhoto::getUrl)
                .collect(Collectors.joining("\n")));
        return dto;
    }

    // ---------- Аренды ----------

    @GetMapping("/rentals")
    public String rentals(Model model) {
        model.addAttribute("pendingRentals", rentalService.findPending());
        model.addAttribute("rentals", rentalService.findAll());
        return "manager/rentals";
    }

    @PostMapping("/rentals/{id}/confirm")
    public String confirmRental(@PathVariable Long id) {
        rentalService.confirm(id);
        return "redirect:/manager/rentals";
    }

    @PostMapping("/rentals/{id}/complete")
    public String completeRental(@PathVariable Long id) {
        rentalService.complete(id);
        return "redirect:/manager/rentals";
    }

    @PostMapping("/rentals/{id}/cancel")
    public String cancelRental(@PathVariable Long id) {
        rentalService.cancelByManager(id);
        return "redirect:/manager/rentals";
    }

    // ---------- Ремонт ----------

    @GetMapping("/repairs")
    public String repairs(Model model) {
        model.addAttribute("repairRequests", repairRequestService.findAll());
        model.addAttribute("repairRequestDto", new RepairRequestDto());
        model.addAttribute("cars", carService.findByStatusIn(CarStatus.AVAILABLE, CarStatus.IN_REPAIR));
        return "manager/repairs";
    }

    @PostMapping("/repairs")
    public String createRepair(@Valid @ModelAttribute("repairRequestDto") RepairRequestDto dto,
                               BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("repairRequests", repairRequestService.findAll());
            model.addAttribute("cars", carService.findByStatusIn(CarStatus.AVAILABLE, CarStatus.IN_REPAIR));
            return "manager/repairs";
        }
        repairRequestService.create(dto);
        return "redirect:/manager/repairs?created=true";
    }

    @PostMapping("/repairs/{id}/start")
    public String startRepair(@PathVariable Long id) {
        repairRequestService.start(id);
        return "redirect:/manager/repairs";
    }

    @PostMapping("/repairs/{id}/done")
    public String doneRepair(@PathVariable Long id) {
        repairRequestService.done(id);
        return "redirect:/manager/repairs";
    }
}
