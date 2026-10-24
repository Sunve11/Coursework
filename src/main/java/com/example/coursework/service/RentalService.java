package com.example.coursework.service;

import com.example.coursework.dto.RentalDto;
import com.example.coursework.exception.BusinessRuleException;
import com.example.coursework.exception.NotFoundException;
import com.example.coursework.model.Car;
import com.example.coursework.model.CarStatus;
import com.example.coursework.model.Rental;
import com.example.coursework.model.RentalStatus;
import com.example.coursework.model.User;
import com.example.coursework.repository.CarRepository;
import com.example.coursework.repository.RentalRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Жизненный цикл аренды и синхронизация статусов автомобиля:
 * заявка клиента (PENDING) -> подтверждение менеджера (ACTIVE, машина RENTED)
 * -> завершение (COMPLETED, машина AVAILABLE); отмена возможна на любом этапе.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RentalService {

    private final RentalRepository rentalRepository;
    private final CarRepository carRepository;
    private final UserService userService;

    public List<Rental> findAll() {
        return rentalRepository.findAllByOrderByStartDateDesc();
    }

    public List<Rental> findPending() {
        return rentalRepository.findByStatusOrderByStartDateDesc(RentalStatus.PENDING);
    }

    public List<Rental> findByClientUsername(String username) {
        User client = userService.getByUsername(username);
        return rentalRepository.findByClientIdOrderByStartDateDesc(client.getId());
    }

    /**
     * Клиент оформляет заявку на аренду. Машина блокируется только при
     * подтверждении, поэтому доступность проверяется ещё раз на confirm.
     */
    @Transactional
    public Rental create(RentalDto dto, String clientUsername) {
        User client = userService.getByUsername(clientUsername);
        Car car = carRepository.findById(dto.getCarId())
                .orElseThrow(() -> new NotFoundException("Автомобиль не найден"));

        if (car.getStatus() != CarStatus.AVAILABLE) {
            throw new BusinessRuleException("Автомобиль сейчас недоступен для аренды");
        }
        if (dto.getEndDate().isBefore(dto.getStartDate())) {
            throw new BusinessRuleException("Дата окончания не может быть раньше даты начала");
        }

        long days = Math.max(1, ChronoUnit.DAYS.between(dto.getStartDate(), dto.getEndDate()));
        BigDecimal totalPrice = car.getPricePerDay().multiply(BigDecimal.valueOf(days));

        Rental rental = rentalRepository.save(Rental.builder()
                .client(client)
                .car(car)
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .totalPrice(totalPrice)
                .status(RentalStatus.PENDING)
                .build());
        log.info("Клиент '{}' оформил аренду #{} на {} ({} сут., {} руб.)",
                clientUsername, rental.getId(), car.getLicensePlate(), days, totalPrice);
        return rental;
    }

    /** Менеджер подтверждает заявку: машина передаётся клиенту (RENTED). */
    @Transactional
    public void confirm(Long rentalId) {
        Rental rental = getRental(rentalId);
        if (rental.getStatus() != RentalStatus.PENDING) {
            throw new BusinessRuleException("Подтвердить можно только заявку, ожидающую подтверждения");
        }
        Car car = rental.getCar();
        if (car.getStatus() != CarStatus.AVAILABLE) {
            throw new BusinessRuleException("Автомобиль уже занят или находится в ремонте");
        }
        car.setStatus(CarStatus.RENTED);
        rental.setStatus(RentalStatus.ACTIVE);
        log.info("Аренда #{} подтверждена, автомобиль {} передан клиенту", rentalId, car.getLicensePlate());
    }

    /** Менеджер завершает активную аренду: машина возвращается в автопарк. */
    @Transactional
    public void complete(Long rentalId) {
        Rental rental = getRental(rentalId);
        if (rental.getStatus() != RentalStatus.ACTIVE) {
            throw new BusinessRuleException("Завершить можно только активную аренду");
        }
        rental.setStatus(RentalStatus.COMPLETED);
        rental.getCar().setStatus(CarStatus.AVAILABLE);
        log.info("Аренда #{} завершена", rentalId);
    }

    /** Отмена менеджером: допустима и для заявки, и для активной аренды. */
    @Transactional
    public void cancelByManager(Long rentalId) {
        Rental rental = getRental(rentalId);
        cancelInternal(rental);
        log.info("Аренда #{} отменена менеджером", rentalId);
    }

    /** Клиент может отозвать только свою заявку до подтверждения. */
    @Transactional
    public void cancelByClient(Long rentalId, String clientUsername) {
        Rental rental = getRental(rentalId);
        if (!rental.getClient().getUsername().equals(clientUsername)) {
            throw new BusinessRuleException("Это не ваша заявка");
        }
        if (rental.getStatus() != RentalStatus.PENDING) {
            throw new BusinessRuleException("Клиент может отменить только заявку, ожидающую подтверждения");
        }
        cancelInternal(rental);
        log.info("Клиент '{}' отменил заявку #{}", clientUsername, rentalId);
    }

    private void cancelInternal(Rental rental) {
        if (rental.getStatus() == RentalStatus.COMPLETED || rental.getStatus() == RentalStatus.CANCELLED) {
            throw new BusinessRuleException("Аренда уже закрыта");
        }
        if (rental.getStatus() == RentalStatus.ACTIVE) {
            rental.getCar().setStatus(CarStatus.AVAILABLE);
        }
        rental.setStatus(RentalStatus.CANCELLED);
    }

    private Rental getRental(Long id) {
        return rentalRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Аренда не найдена"));
    }
}
