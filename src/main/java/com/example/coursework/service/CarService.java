package com.example.coursework.service;

import com.example.coursework.dto.CarDto;
import com.example.coursework.exception.BusinessRuleException;
import com.example.coursework.exception.NotFoundException;
import com.example.coursework.model.Car;
import com.example.coursework.model.CarStatus;
import com.example.coursework.repository.CarRepository;
import com.example.coursework.repository.RentalRepository;
import com.example.coursework.repository.RepairRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Управление автопарком: CRUD автомобилей, поиск, защита от удаления
 * записей, на которые ссылаются аренды или заявки на ремонт.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CarService {

    private final CarRepository carRepository;
    private final RentalRepository rentalRepository;
    private final RepairRequestRepository repairRequestRepository;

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

    public Car findById(Long id) {
        return carRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Автомобиль не найден"));
    }

    public boolean existsByLicensePlate(String licensePlate) {
        return carRepository.existsByLicensePlateIgnoreCase(licensePlate);
    }

    @Transactional
    public Car create(CarDto dto) {
        String plate = normalizePlate(dto.getLicensePlate());
        if (carRepository.existsByLicensePlateIgnoreCase(plate)) {
            throw new BusinessRuleException("Автомобиль с таким госномером уже есть в автопарке");
        }
        Car car = carRepository.save(Car.builder()
                .brand(dto.getBrand().trim())
                .model(dto.getModel().trim())
                .licensePlate(plate)
                .pricePerDay(dto.getPricePerDay())
                .status(CarStatus.AVAILABLE)
                .build());
        log.info("Добавлен автомобиль {} {}", car.getBrand(), car.getModel());
        return car;
    }

    @Transactional
    public Car update(Long id, CarDto dto) {
        Car car = findById(id);
        String plate = normalizePlate(dto.getLicensePlate());
        if (carRepository.existsByLicensePlateIgnoreCaseAndIdNot(plate, id)) {
            throw new BusinessRuleException("Автомобиль с таким госномером уже есть в автопарке");
        }
        car.setBrand(dto.getBrand().trim());
        car.setModel(dto.getModel().trim());
        car.setLicensePlate(plate);
        car.setPricePerDay(dto.getPricePerDay());
        return car;
    }

    @Transactional
    public void delete(Long id) {
        Car car = findById(id);
        if (rentalRepository.existsByCarId(id)) {
            throw new BusinessRuleException("Нельзя удалить автомобиль, с которым связаны аренды");
        }
        if (repairRequestRepository.existsByCarId(id)) {
            throw new BusinessRuleException("Сначала удалите заявки на ремонт этого автомобиля");
        }
        carRepository.delete(car);
        log.info("Удалён автомобиль {} ({})", car.getBrand() + " " + car.getModel(), car.getLicensePlate());
    }

    private String normalizePlate(String plate) {
        return plate.trim().toUpperCase();
    }
}
