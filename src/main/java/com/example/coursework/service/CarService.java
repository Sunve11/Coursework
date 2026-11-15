package com.example.coursework.service;

import com.example.coursework.dto.CarDto;
import com.example.coursework.exception.BusinessRuleException;
import com.example.coursework.exception.NotFoundException;
import com.example.coursework.model.Car;
import com.example.coursework.model.CarPhoto;
import com.example.coursework.model.CarStatus;
import com.example.coursework.repository.CarRepository;
import com.example.coursework.repository.RentalRepository;
import com.example.coursework.util.Messages;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Управление автопарком: CRUD автомобилей, поиск, защита от удаления
 * записей, на которые ссылаются аренды.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CarService {

    private final CarRepository carRepository;
    private final RentalRepository rentalRepository;
    private final Messages messages;

    public List<Car> findAll() {
        return carRepository.findAll(Sort.by("brand", "model"));
    }

    /** Поиск по марке, модели или госномеру; пустая строка возвращает весь автопарк. */
    public List<Car> search(String query) {
        if (query == null || query.isBlank()) {
            return findAll();
        }
        return carRepository.search(query.trim());
    }

    public List<Car> findByStatus(CarStatus status) {
        return carRepository.findByStatusOrderByBrandAsc(status);
    }

    public List<Car> findByStatusIn(CarStatus... statuses) {
        return carRepository.findByStatusInOrderByBrandAsc(List.of(statuses));
    }

    public long count() {
        return carRepository.count();
    }

    /**
     * id машин, находящихся в аренде сегодня (есть подтверждённая аренда,
     * покрывающая текущую дату). Используется для вычисляемого бейджа
     * занятости: хранимый статус машины больше не меняется арендами.
     */
    public Set<Long> busyCarIdsToday() {
        return new HashSet<>(rentalRepository.findCarIdsBusyOn(
                com.example.coursework.model.RentalStatus.ACTIVE, LocalDate.now()));
    }

    public Car findById(Long id) {
        return carRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(messages.get("error.car.notFound")));
    }

    public boolean existsByLicensePlate(String licensePlate) {
        return carRepository.existsByLicensePlateIgnoreCase(licensePlate);
    }

    @Transactional
    public Car create(CarDto dto) {
        String plate = normalizePlate(dto.getLicensePlate());
        if (carRepository.existsByLicensePlateIgnoreCase(plate)) {
            throw new BusinessRuleException(messages.get("biz.plate.duplicate"));
        }
        Car car = Car.builder()
                .brand(dto.getBrand().trim())
                .model(dto.getModel().trim())
                .releaseYear(dto.getYear())
                .trimLevel(dto.getTrim())
                .licensePlate(plate)
                .pricePerDay(dto.getPricePerDay())
                .status(CarStatus.AVAILABLE)
                .photoUrl(dto.getPhotoUrl())
                .engineVolume(dto.getEngineVolume())
                .driveType(dto.getDriveType())
                .transmission(dto.getTransmission())
                .fuelType(dto.getFuelType())
                .build();
        applyGallery(car, dto.getExtraPhotoUrls());
        car = carRepository.save(car);
        log.info("Added car {} {}", car.getBrand(), car.getModel());
        return car;
    }

    @Transactional
    public Car update(Long id, CarDto dto) {
        Car car = findById(id);
        String plate = normalizePlate(dto.getLicensePlate());
        if (carRepository.existsByLicensePlateIgnoreCaseAndIdNot(plate, id)) {
            throw new BusinessRuleException(messages.get("biz.plate.duplicate"));
        }
        car.setBrand(dto.getBrand().trim());
        car.setModel(dto.getModel().trim());
        car.setReleaseYear(dto.getYear());
        car.setTrimLevel(dto.getTrim());
        car.setLicensePlate(plate);
        car.setPricePerDay(dto.getPricePerDay());
        car.setPhotoUrl(dto.getPhotoUrl());
        car.setEngineVolume(dto.getEngineVolume());
        car.setDriveType(dto.getDriveType());
        car.setTransmission(dto.getTransmission());
        car.setFuelType(dto.getFuelType());
        applyGallery(car, dto.getExtraPhotoUrls());
        return car;
    }

    @Transactional
    public void delete(Long id) {
        Car car = findById(id);
        if (rentalRepository.existsByCarId(id)) {
            throw new BusinessRuleException(messages.get("biz.car.hasRentals"));
        }
        carRepository.delete(car);
        log.info("Deleted car {} ({})", car.getBrand() + " " + car.getModel(), car.getLicensePlate());
    }

    /**
     * Наполнение демо-данных: машина ищется по марке и модели (позволяет
     * переносить демо-автопарк на новые форматы номеров без потери id и
     * связанных аренд); если найдена — обновляются номер, цена, фото и
     * характеристики, иначе создаётся новая запись.
     */
    @Transactional
    public void upsertDemoCar(CarDto dto) {
        Optional<Car> existing = carRepository.findByBrandAndModelIgnoreCase(
                dto.getBrand(), dto.getModel());
        if (existing.isPresent()) {
            Car car = existing.get();
            car.setLicensePlate(normalizePlate(dto.getLicensePlate()));
            car.setReleaseYear(dto.getYear());
            car.setTrimLevel(dto.getTrim());
            car.setPricePerDay(dto.getPricePerDay());
            car.setPhotoUrl(dto.getPhotoUrl());
            car.setEngineVolume(dto.getEngineVolume());
            car.setDriveType(dto.getDriveType());
            car.setTransmission(dto.getTransmission());
            car.setFuelType(dto.getFuelType());
            applyGallery(car, dto.getExtraPhotoUrls());
            return;
        }
        create(dto);
    }

    /** Перестраивает галерею дополнительных фото из текста (URL на каждой строке). */
    private void applyGallery(Car car, String extraPhotoUrls) {
        car.getPhotos().clear();
        if (extraPhotoUrls == null || extraPhotoUrls.isBlank()) {
            return;
        }
        int position = 0;
        for (String line : extraPhotoUrls.split("\\r?\\n")) {
            String url = line.trim();
            if (!url.isBlank()) {
                car.getPhotos().add(CarPhoto.builder()
                        .car(car)
                        .url(url)
                        .position(position++)
                        .build());
            }
        }
    }

    private String normalizePlate(String plate) {
        return plate.trim().toUpperCase().replaceAll("\\s+", " ");
    }
}
