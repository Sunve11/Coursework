package com.example.coursework.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Форма оформления аренды клиентом.
 */
@Data
public class RentalDto {

    @NotNull(message = "{rental.car.notNull}")
    private Long carId;

    @NotNull(message = "{rental.start.notNull}")
    @FutureOrPresent(message = "{rental.start.past}")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @NotNull(message = "{rental.end.notNull}")
    @FutureOrPresent(message = "{rental.end.past}")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;
}
