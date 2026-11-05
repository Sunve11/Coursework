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
import java.util.List;

/**
 * Наполнение базы демонстрационными данными при запуске:
 *  - три учётные записи (по одной на каждую роль) создаются один раз;
 *  - автопарк из 12 автомобилей поддерживается актуальным при каждом
 *    старте: новые демо-машины добавляются, у существующих обновляются
 *    цена (USD) и фото.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserService userService;
    private final CarService carService;

    @Override
    public void run(String... args) {
        if (!userService.existsByUsername("admin")) {
            userService.createUser("admin", "admin123", Role.ADMIN);
            userService.createUser("manager", "manager123", Role.MANAGER);
            userService.createUser("client", "client123", Role.CLIENT);
            log.info("Demo accounts created: admin/admin123, manager/manager123, client/client123");
        }
        demoCars().forEach(carService::upsertDemoCar);
        log.info("Demo fleet is up to date ({} cars)", carService.count());
    }

    private static List<CarDto> demoCars() {
        return List.of(
                car("Toyota", "Camry", "А123ВС77", "55", "/img/cars/toyota-camry.svg"),
                car("Kia", "Rio", "В456ЕК123", "35", "/img/cars/kia-rio.svg"),
                car("Hyundai", "Solaris", "Е777ММ50", "33", "/img/cars/hyundai-solaris.svg"),
                car("Skoda", "Octavia", "К203ТХ99", "48", "/img/cars/skoda-octavia.svg"),
                car("Lada", "Vesta", "О555ОР77", "28", "/img/cars/lada-vesta.svg"),
                car("Volkswagen", "Tiguan", "Т678УХ77", "65", "/img/cars/vw-tiguan.svg"),
                car("Toyota", "RAV4", "Р901ВВ99", "70", "/img/cars/toyota-rav4.svg"),
                car("Honda", "CR-V", "Х234СС77", "68", "/img/cars/honda-crv.svg"),
                car("Mazda", "CX-5", "М567КХ77", "60", "/img/cars/mazda-cx5.svg"),
                car("BMW", "530i", "В891МН77", "110", "/img/cars/bmw-5series.svg"),
                car("Mercedes-Benz", "E200", "Е345ТМ97", "115", "/img/cars/mercedes-e200.svg"),
                car("Audi", "A4", "А678ОР99", "95", "/img/cars/audi-a4.svg")
        );
    }

    private static CarDto car(String brand, String model, String plate, String price, String photoUrl) {
        CarDto dto = new CarDto();
        dto.setBrand(brand);
        dto.setModel(model);
        dto.setLicensePlate(plate);
        dto.setPricePerDay(new BigDecimal(price));
        dto.setPhotoUrl(photoUrl);
        return dto;
    }
}
