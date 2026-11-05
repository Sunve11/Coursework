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
import com.example.coursework.util.Messages;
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
    private final Messages messages;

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
                .orElseThrow(() -> new NotFoundException(messages.get("error.car.notFound")));

        if (car.getStatus() != CarStatus.AVAILABLE) {
            throw new BusinessRuleException(messages.get("biz.car.busy"));
        }
        if (dto.getEndDate().isBefore(dto.getStartDate())) {
            throw new BusinessRuleException(messages.get("biz.dates.wrong"));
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
        log.info("Client '{}' created rental #{} for {} ({} day(s), total {})",
                clientUsername, rental.getId(), car.getLicensePlate(), days, totalPrice);
        return rental;
    }

    /** Менеджер подтверждает заявку: машина передаётся клиенту (RENTED). */
    @Transactional
    public void confirm(Long rentalId) {
        Rental rental = getRental(rentalId);
        if (rental.getStatus() != RentalStatus.PENDING) {
            throw new BusinessRuleException(messages.get("biz.rental.notPending"));
        }
        Car car = rental.getCar();
        if (car.getStatus() != CarStatus.AVAILABLE) {
            throw new BusinessRuleException(messages.get("biz.car.unavailable"));
        }
        car.setStatus(CarStatus.RENTED);
        rental.setStatus(RentalStatus.ACTIVE);
        log.info("Rental #{} confirmed, car {} handed over to client", rentalId, car.getLicensePlate());
    }

    /** Менеджер завершает активную аренду: машина возвращается в автопарк. */
    @Transactional
    public void complete(Long rentalId) {
        Rental rental = getRental(rentalId);
        if (rental.getStatus() != RentalStatus.ACTIVE) {
            throw new BusinessRuleException(messages.get("biz.rental.notActive"));
        }
        rental.setStatus(RentalStatus.COMPLETED);
        rental.getCar().setStatus(CarStatus.AVAILABLE);
        log.info("Rental #{} completed", rentalId);
    }

    /** Отмена менеджером: допустима и для заявки, и для активной аренды. */
    @Transactional
    public void cancelByManager(Long rentalId) {
        Rental rental = getRental(rentalId);
        cancelInternal(rental);
        log.info("Rental #{} cancelled by manager", rentalId);
    }

    /** Клиент может отозвать только свою заявку до подтверждения. */
    @Transactional
    public void cancelByClient(Long rentalId, String clientUsername) {
        Rental rental = getRental(rentalId);
        if (!rental.getClient().getUsername().equals(clientUsername)) {
            throw new BusinessRuleException(messages.get("biz.not.yours"));
        }
        if (rental.getStatus() != RentalStatus.PENDING) {
            throw new BusinessRuleException(messages.get("biz.client.onlyPending"));
        }
        cancelInternal(rental);
        log.info("Client '{}' cancelled request #{}", clientUsername, rentalId);
    }

    private void cancelInternal(Rental rental) {
        if (rental.getStatus() == RentalStatus.COMPLETED || rental.getStatus() == RentalStatus.CANCELLED) {
            throw new BusinessRuleException(messages.get("biz.rental.closed"));
        }
        if (rental.getStatus() == RentalStatus.ACTIVE) {
            rental.getCar().setStatus(CarStatus.AVAILABLE);
        }
        rental.setStatus(RentalStatus.CANCELLED);
    }

    private Rental getRental(Long id) {
        return rentalRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(messages.get("error.rental.notFound")));
    }
}
