package com.example.coursework.service;

import com.example.coursework.dto.RentalDto;
import com.example.coursework.exception.BusinessRuleException;
import com.example.coursework.model.Car;
import com.example.coursework.model.CarStatus;
import com.example.coursework.model.Rental;
import com.example.coursework.model.RentalStatus;
import com.example.coursework.model.Role;
import com.example.coursework.model.User;
import com.example.coursework.repository.CarRepository;
import com.example.coursework.repository.RentalRepository;
import com.example.coursework.util.Messages;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

/**
 * Юнит-тесты бизнес-логики аренды: расчёт стоимости, запрет пересечения
 * периодов, запрет отмены чужой заявки. Репозитории замоканы — Spring
 * контекст и база не используются.
 */
@ExtendWith(MockitoExtension.class)
class RentalServiceTest {

    private static final LocalDate DEC_1 = LocalDate.of(2026, 12, 1);
    private static final LocalDate DEC_4 = LocalDate.of(2026, 12, 4);

    @Mock
    private RentalRepository rentalRepository;
    @Mock
    private CarRepository carRepository;
    @Mock
    private UserService userService;
    @Mock
    private Messages messages;

    @InjectMocks
    private RentalService rentalService;

    private User client;
    private Car camry;

    @BeforeEach
    void setUp() {
        client = User.builder().id(1L).username("client").role(Role.CLIENT).build();
        camry = Car.builder().id(13L).brand("Toyota").model("Camry")
                .licensePlate("1111 AB-4").pricePerDay(new BigDecimal("55"))
                .status(CarStatus.AVAILABLE).build();
        // все бизнес-ошибки в тестах возвращают текст ключа
        lenient().when(messages.get(anyString())).thenReturn("ошибка");
    }

    private RentalDto rentalDto(LocalDate start, LocalDate end) {
        RentalDto dto = new RentalDto();
        dto.setCarId(13L);
        dto.setStartDate(start);
        dto.setEndDate(end);
        return dto;
    }

    @Test
    void createCalculatesTotalPriceByDays() {
        when(userService.getByUsername("client")).thenReturn(client);
        when(carRepository.findById(13L)).thenReturn(Optional.of(camry));
        when(rentalRepository.existsByCarIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                eq(13L), eq(RentalStatus.ACTIVE), any(), any())).thenReturn(false);
        when(rentalRepository.save(any(Rental.class))).thenAnswer(inv -> inv.getArgument(0));

        // 3 дня × 55 $ = 165 $
        Rental rental = rentalService.create(rentalDto(DEC_1, DEC_4), "client");

        assertEquals(new BigDecimal("165"), rental.getTotalPrice());
        assertEquals(RentalStatus.PENDING, rental.getStatus());
        assertEquals(camry, rental.getCar());
    }

    @Test
    void createRejectsPeriodOverlappingConfirmedRental() {
        when(userService.getByUsername("client")).thenReturn(client);
        when(carRepository.findById(13L)).thenReturn(Optional.of(camry));
        when(rentalRepository.existsByCarIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                eq(13L), eq(RentalStatus.ACTIVE), any(), any())).thenReturn(true);

        assertThrows(BusinessRuleException.class,
                () -> rentalService.create(rentalDto(DEC_1, DEC_4), "client"));
    }

    @Test
    void confirmRejectsWhenAnotherActiveRentalOverlaps() {
        Rental pending = Rental.builder().id(5L).car(camry).client(client)
                .status(RentalStatus.PENDING).startDate(DEC_1).endDate(DEC_4).build();
        when(rentalRepository.findById(5L)).thenReturn(Optional.of(pending));
        when(rentalRepository.existsByCarIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqualAndIdNot(
                eq(13L), eq(RentalStatus.ACTIVE), any(), any(), eq(5L))).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> rentalService.confirm(5L));
        // заявку менеджер не подтвердил
        assertEquals(RentalStatus.PENDING, pending.getStatus());
    }

    @Test
    void confirmAcceptsNonOverlappingPeriod() {
        Rental pending = Rental.builder().id(5L).car(camry).client(client)
                .status(RentalStatus.PENDING).startDate(DEC_1).endDate(DEC_4).build();
        when(rentalRepository.findById(5L)).thenReturn(Optional.of(pending));
        when(rentalRepository.existsByCarIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqualAndIdNot(
                eq(13L), eq(RentalStatus.ACTIVE), any(), any(), eq(5L))).thenReturn(false);

        rentalService.confirm(5L);

        assertEquals(RentalStatus.ACTIVE, pending.getStatus());
        // статус машины не меняется: она доступна для других дат
        assertEquals(CarStatus.AVAILABLE, camry.getStatus());
    }

    @Test
    void cancelByClientRejectsSomeoneElsesRequest() {
        User other = User.builder().id(2L).username("other").role(Role.CLIENT).build();
        Rental foreign = Rental.builder().id(7L).car(camry).client(other)
                .status(RentalStatus.PENDING).startDate(DEC_1).endDate(DEC_4).build();
        when(rentalRepository.findById(7L)).thenReturn(Optional.of(foreign));

        assertThrows(BusinessRuleException.class, () -> rentalService.cancelByClient(7L, "client"));
        assertEquals(RentalStatus.PENDING, foreign.getStatus());
    }

    @Test
    void completeRejectsNotActiveRental() {
        Rental pending = Rental.builder().id(5L).car(camry).client(client)
                .status(RentalStatus.PENDING).startDate(DEC_1).endDate(DEC_4).build();
        when(rentalRepository.findById(5L)).thenReturn(Optional.of(pending));

        assertThrows(BusinessRuleException.class, () -> rentalService.complete(5L));
        assertEquals(RentalStatus.PENDING, pending.getStatus());
    }
}
