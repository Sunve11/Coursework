package com.example.coursework.service;

import com.example.coursework.dto.RepairRequestDto;
import com.example.coursework.exception.BusinessRuleException;
import com.example.coursework.exception.NotFoundException;
import com.example.coursework.model.Car;
import com.example.coursework.model.CarStatus;
import com.example.coursework.model.RepairRequest;
import com.example.coursework.model.RepairStatus;
import com.example.coursework.repository.CarRepository;
import com.example.coursework.repository.RepairRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Заявки на ремонт. При создании заявки свободная машина переводится
 * в статус IN_REPAIR; после закрытия последней заявки возвращается
 * в статус AVAILABLE.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RepairRequestService {

    private final RepairRequestRepository repairRequestRepository;
    private final CarRepository carRepository;

    public List<RepairRequest> findAll() {
        return repairRequestRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public RepairRequest create(RepairRequestDto dto) {
        Car car = carRepository.findById(dto.getCarId())
                .orElseThrow(() -> new NotFoundException("Автомобиль не найден"));
        if (car.getStatus() == CarStatus.RENTED) {
            throw new BusinessRuleException("Нельзя отправить в ремонт автомобиль, который находится в аренде");
        }
        if (car.getStatus() == CarStatus.AVAILABLE) {
            car.setStatus(CarStatus.IN_REPAIR);
        }
        RepairRequest request = repairRequestRepository.save(RepairRequest.builder()
                .car(car)
                .description(dto.getDescription().trim())
                .status(RepairStatus.NEW)
                .build());
        log.info("Создана заявка на ремонт #{} для автомобиля {}", request.getId(), car.getLicensePlate());
        return request;
    }

    @Transactional
    public void start(Long requestId) {
        RepairRequest request = getRequest(requestId);
        if (request.getStatus() != RepairStatus.NEW) {
            throw new BusinessRuleException("Приступить к работе можно только по заявке в статусе «Новая»");
        }
        request.setStatus(RepairStatus.IN_PROGRESS);
    }

    @Transactional
    public void done(Long requestId) {
        RepairRequest request = getRequest(requestId);
        if (request.getStatus() != RepairStatus.IN_PROGRESS) {
            throw new BusinessRuleException("Завершить можно только заявку в работе");
        }
        request.setStatus(RepairStatus.DONE);

        Car car = request.getCar();
        boolean hasOtherActiveRequests = repairRequestRepository.existsByCarIdAndStatusIn(
                car.getId(), List.of(RepairStatus.NEW, RepairStatus.IN_PROGRESS));
        if (!hasOtherActiveRequests && car.getStatus() == CarStatus.IN_REPAIR) {
            car.setStatus(CarStatus.AVAILABLE);
            log.info("Автомобиль {} снова доступен для аренды", car.getLicensePlate());
        }
    }

    private RepairRequest getRequest(Long id) {
        return repairRequestRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Заявка на ремонт не найдена"));
    }
}
