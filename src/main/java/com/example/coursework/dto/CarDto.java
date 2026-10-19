package com.example.coursework.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Форма добавления/редактирования автомобиля.
 * Поле id заполнено только при редактировании существующей записи.
 */
@Data
public class CarDto {

    private Long id;

    @NotBlank(message = "Укажите марку")
    @Size(max = 50, message = "Марка не должна превышать 50 символов")
    private String brand;

    @NotBlank(message = "Укажите модель")
    @Size(max = 50, message = "Модель не должна превышать 50 символов")
    private String model;

    /**
     * Российский госномер: буква, три цифры, две буквы, код региона из 2-3 цифр.
     * Разрешены буквы кириллического алфавита, используемые на номерах,
     * и их латинские аналоги (для ввода с латинской раскладки).
     */
    @NotBlank(message = "Укажите государственный номер")
    @Pattern(regexp = "[АВЕКМНОРСТУХABEKMHOPCTYX]\\d{3}[АВЕКМНОРСТУХABEKMHOPCTYX]{2}\\d{2,3}",
            flags = Pattern.Flag.CASE_INSENSITIVE,
            message = "Госномер должен иметь формат А123ВС77")
    private String licensePlate;

    @NotNull(message = "Укажите цену за сутки")
    @Positive(message = "Цена должна быть больше нуля")
    @Digits(integer = 8, fraction = 2, message = "Некорректное значение цены")
    private BigDecimal pricePerDay;
}
