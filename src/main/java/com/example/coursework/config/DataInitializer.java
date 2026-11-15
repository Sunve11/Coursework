package com.example.coursework.config;

import com.example.coursework.dto.CarDto;
import com.example.coursework.model.DriveType;
import com.example.coursework.model.FuelType;
import com.example.coursework.model.Role;
import com.example.coursework.model.Transmission;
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
 *  - три учётные записи (по одной на каждую роль) создаются один раз,
 *    email поддерживается актуальным даже для баз, созданных раньше;
 *  - автопарк из 12 автомобилей поддерживается актуальным при каждом
 *    старте: новые демо-машины добавляются, у существующих обновляются
 *    номер (белорусский формат), цена, фото и характеристики. Машины
 *    ищутся по марке и модели, поэтому id и связи сохраняются.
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
            userService.createUser("admin", "admin@carrent.com", "admin123", Role.ADMIN);
            userService.createUser("manager", "manager@carrent.com", "manager123", Role.MANAGER);
            userService.createUser("client", "client@carrent.com", "client123", Role.CLIENT);
            log.info("Demo accounts created: admin/admin123, manager/manager123, client/client123");
        } else {
            // Базы, созданные до появления входа по email
            userService.setEmailIfMissing("admin", "admin@carrent.com");
            userService.setEmailIfMissing("manager", "manager@carrent.com");
            userService.setEmailIfMissing("client", "client@carrent.com");
        }
        demoCars().forEach(carService::upsertDemoCar);
        log.info("Demo fleet is up to date ({} cars)", carService.count());
    }

    private static List<CarDto> demoCars() {
        return List.of(
                car("Toyota", "Camry", "1111 AB-4", "55", "/img/cars/toyota-camry.svg",
                        "2.5", DriveType.FRONT, Transmission.AUTOMATIC, FuelType.PETROL,
                        2022, "Prestige", List.of("/img/cars/interior-1.svg", "/img/cars/exterior-2.svg")),
                car("Kia", "Rio", "2222 BE-4", "35", "/img/cars/kia-rio.svg",
                        "1.6", DriveType.FRONT, Transmission.AUTOMATIC, FuelType.PETROL,
                        2021, "Comfort", List.of("/img/cars/interior-2.svg", "/img/cars/exterior-2.svg")),
                car("Hyundai", "Solaris", "3333 KA-4", "33", "/img/cars/hyundai-solaris.svg",
                        "1.6", DriveType.FRONT, Transmission.MANUAL, FuelType.PETROL,
                        2021, "Active", List.of("/img/cars/interior-1.svg", "/img/cars/exterior-2.svg")),
                car("Skoda", "Octavia", "4444 MI-4", "48", "/img/cars/skoda-octavia.svg",
                        "1.4", DriveType.FRONT, Transmission.AUTOMATIC, FuelType.PETROL,
                        2022, "Style", List.of("/img/cars/interior-2.svg", "/img/cars/exterior-2.svg")),
                car("Lada", "Vesta", "5555 HP-7", "28", "/img/cars/lada-vesta.svg",
                        "1.8", DriveType.FRONT, Transmission.MANUAL, FuelType.PETROL,
                        2022, "Luxe", List.of("/img/cars/interior-1.svg", "/img/cars/exterior-2.svg")),
                car("Volkswagen", "Tiguan", "6666 OC-2", "65", "/img/cars/vw-tiguan.svg",
                        "2.0", DriveType.ALL, Transmission.AUTOMATIC, FuelType.DIESEL,
                        2021, "Elegance", List.of("/img/cars/interior-2.svg", "/img/cars/exterior-2.svg")),
                car("Toyota", "RAV4", "7777 TX-4", "70", "/img/cars/toyota-rav4.svg",
                        "2.5", DriveType.ALL, Transmission.CVT, FuelType.HYBRID,
                        2022, "Prestige", List.of("/img/cars/interior-1.svg", "/img/cars/exterior-2.svg")),
                car("Honda", "CR-V", "8888 PC-3", "68", "/img/cars/honda-crv.svg",
                        "1.5", DriveType.ALL, Transmission.CVT, FuelType.PETROL,
                        2021, "Executive", List.of("/img/cars/interior-2.svg", "/img/cars/exterior-2.svg")),
                car("Mazda", "CX-5", "9999 XB-1", "60", "/img/cars/mazda-cx5.svg",
                        "2.5", DriveType.ALL, Transmission.AUTOMATIC, FuelType.PETROL,
                        2022, "Supreme", List.of("/img/cars/interior-1.svg", "/img/cars/exterior-2.svg")),
                car("BMW", "530i", "1010 IK-4", "110", "/img/cars/bmw-5series.svg",
                        "2.0", DriveType.REAR, Transmission.AUTOMATIC, FuelType.PETROL,
                        2023, "M Sport", List.of("/img/cars/interior-2.svg", "/img/cars/exterior-2.svg")),
                car("Mercedes-Benz", "E200", "2020 ME-5", "115", "/img/cars/mercedes-e200.svg",
                        "2.0", DriveType.REAR, Transmission.AUTOMATIC, FuelType.PETROL,
                        2023, "Avantgarde", List.of("/img/cars/interior-1.svg", "/img/cars/exterior-2.svg")),
                car("Audi", "A4", "3030 CT-2", "95", "/img/cars/audi-a4.svg",
                        "2.0", DriveType.ALL, Transmission.AUTOMATIC, FuelType.DIESEL,
                        2022, "S line", List.of("/img/cars/interior-2.svg", "/img/cars/exterior-2.svg"))
        );
    }

    private static CarDto car(String brand, String model, String plate, String price, String photoUrl,
                              String engineVolume, DriveType driveType, Transmission transmission,
                              FuelType fuelType, int year, String trim, List<String> gallery) {
        CarDto dto = new CarDto();
        dto.setBrand(brand);
        dto.setModel(model);
        dto.setLicensePlate(plate);
        dto.setPricePerDay(new BigDecimal(price));
        dto.setPhotoUrl(photoUrl);
        dto.setEngineVolume(new BigDecimal(engineVolume));
        dto.setDriveType(driveType);
        dto.setTransmission(transmission);
        dto.setFuelType(fuelType);
        dto.setYear(year);
        dto.setTrim(trim);
        dto.setExtraPhotoUrls(String.join("\n", gallery));
        return dto;
    }
}
