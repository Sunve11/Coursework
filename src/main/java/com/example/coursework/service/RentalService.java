package com.example.coursework.service;

import com.example.coursework.dto.RentalDto;
import com.example.coursework.exception.BusinessRuleException;
import com.example.coursework.exception.NotFoundException;
import com.example.coursework.model.Car;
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
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Бронирование по датам: подтверждённая аренда занимает автомобиль только
 * на свой период, остальные даты остаются доступны другим клиентам.
 * Пересечение периодов проверяется при оформлении заявки и повторно —
 * при подтверждении менеджером (две непересекающиеся заявки могут
 * подтверждаться обе, а пересекающиеся — только первая).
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
     * Клиент оформляет заявку на аренду. Даты проверяются на пересечение
     * с уже подтверждёнными арендами этой машины; сама машина остаётся
     * доступной для других дат.
     */
    @Transactional
    public Rental create(RentalDto dto, String clientUsername) {
        User client = userService.getByUsername(clientUsername);
        Car car = carRepository.findById(dto.getCarId())
                .orElseThrow(() -> new NotFoundException(messages.get("error.car.notFound")));

        if (dto.getEndDate().isBefore(dto.getStartDate())) {
            throw new BusinessRuleException(messages.get("biz.dates.wrong"));
        }
        if (isPeriodBooked(car.getId(), dto.getStartDate(), dto.getEndDate(), null)) {
            throw new BusinessRuleException(messages.get("biz.car.dates.busy"));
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

    /**
     * Менеджер подтверждает заявку: статус становится ACTIVE, статус
     * самой машины не меняется — она остаётся доступной для других дат.
     * Повторная проверка пересечения защищает от подтверждения двух
     * конкурирующих заявок на одни даты.
     */
    @Transactional
    public void confirm(Long rentalId) {
        Rental rental = getRental(rentalId);
        if (rental.getStatus() != RentalStatus.PENDING) {
            throw new BusinessRuleException(messages.get("biz.rental.notPending"));
        }
        if (isPeriodBooked(rental.getCar().getId(), rental.getStartDate(), rental.getEndDate(), rental.getId())) {
            throw new BusinessRuleException(messages.get("biz.car.dates.busy"));
        }
        rental.setStatus(RentalStatus.ACTIVE);
        log.info("Rental #{} confirmed for car {} (dates {}..{}) — car stays available for other dates",
                rentalId, rental.getCar().getLicensePlate(), rental.getStartDate(), rental.getEndDate());
    }

    /** Менеджер завершает аренду: период освобождается. */
    @Transactional
    public void complete(Long rentalId) {
        Rental rental = getRental(rentalId);
        if (rental.getStatus() != RentalStatus.ACTIVE) {
            throw new BusinessRuleException(messages.get("biz.rental.notActive"));
        }
        rental.setStatus(RentalStatus.COMPLETED);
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
        rental.setStatus(RentalStatus.CANCELLED);
    }

    /** Пересекается ли период с подтверждёнными арендами машины (optionally исключая саму заявку). */
    private boolean isPeriodBooked(Long carId, LocalDate startDate, LocalDate endDate, Long excludeRentalId) {
        return excludeRentalId == null
                ? rentalRepository.existsByCarIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        carId, RentalStatus.ACTIVE, endDate, startDate)
                : rentalRepository.existsByCarIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqualAndIdNot(
                        carId, RentalStatus.ACTIVE, endDate, startDate, excludeRentalId);
    }

    private Rental getRental(Long id) {
        return rentalRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(messages.get("error.rental.notFound")));
    }
}
