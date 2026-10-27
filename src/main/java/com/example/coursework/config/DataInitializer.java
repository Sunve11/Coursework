package com.example.coursework.config;

import com.example.coursework.dto.CarDto;
import com.example.coursework.model.Role;
import com.example.coursework.service.CarService;
import com.example.coursework.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Наполняет базу демонстрационными данными при первом запуске:
 * три учётные записи (по одной на каждую роль) и несколько автомобилей.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserService userService;
    private final CarService carService;

    @Override
    public void run(String... args) {
        if (userService.existsByUsername("admin")) {
            return;
        }

        userService.createUser("admin", "admin123", Role.ADMIN);
        userService.createUser("manager", "manager123", Role.MANAGER);
        userService.createUser("client", "client123", Role.CLIENT);

        carService.create(car("Toyota", "Camry", "А123ВС77", "5500"));
        carService.create(car("Kia", "Rio", "В456ЕК123", "3800"));
        carService.create(car("Hyundai", "Solaris", "Е777ММ50", "3600"));
        carService.create(car("Skoda", "Octavia", "К203ТХ99", "4800"));
        carService.create(car("Lada", "Vesta", "О555ОР77", "3000"));

        log.info("Демо-данные загружены. Учётные записи: admin/admin123, manager/manager123, client/client123");
    }

    private static CarDto car(String brand, String model, String plate, String price) {
        CarDto dto = new CarDto();
        dto.setBrand(brand);
        dto.setModel(model);
        dto.setLicensePlate(plate);
        dto.setPricePerDay(new BigDecimal(price));
        return dto;
    }
}
