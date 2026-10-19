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

    @NotNull(message = "Не выбран автомобиль")
    private Long carId;

    @NotNull(message = "Укажите дату начала аренды")
    @FutureOrPresent(message = "Дата начала не может быть в прошлом")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @NotNull(message = "Укажите дату окончания аренды")
    @FutureOrPresent(message = "Дата окончания не может быть в прошлом")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;
}
