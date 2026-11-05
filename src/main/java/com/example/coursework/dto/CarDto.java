package com.example.coursework.dto;

import com.example.coursework.model.DriveType;
import com.example.coursework.model.FuelType;
import com.example.coursework.model.Transmission;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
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

    @NotBlank(message = "{car.brand.notBlank}")
    @Size(max = 50, message = "{car.brand.size}")
    private String brand;

    @NotBlank(message = "{car.model.notBlank}")
    @Size(max = 50, message = "{car.model.size}")
    private String model;

    /**
     * Российский госномер: буква, три цифры, две буквы, код региона из 2-3 цифр.
     * Разрешены буквы кириллического алфавита, используемые на номерах,
     * и их латинские аналоги (для ввода с латинской раскладки).
     */
    @NotBlank(message = "{car.plate.notBlank}")
    @Pattern(regexp = "[АВЕКМНОРСТУХABEKMHOPCTYX]\\d{3}[АВЕКМНОРСТУХABEKMHOPCTYX]{2}\\d{2,3}",
            flags = Pattern.Flag.CASE_INSENSITIVE,
            message = "{car.plate.pattern}")
    private String licensePlate;

    @NotNull(message = "{car.price.notNull}")
    @Positive(message = "{car.price.positive}")
    @Digits(integer = 8, fraction = 2, message = "{car.price.digits}")
    private BigDecimal pricePerDay;

    /** Ссылка на фото, например /img/cars/toyota-camry.svg (необязательно). */
    @Size(max = 255, message = "{car.photo.size}")
    private String photoUrl;

    /** Объём двигателя, литры. */
    @NotNull(message = "{car.volume.notNull}")
    @DecimalMin(value = "0.5", message = "{car.volume.range}")
    @DecimalMax(value = "8.0", message = "{car.volume.range}")
    @Digits(integer = 1, fraction = 1, message = "{car.volume.range}")
    private BigDecimal engineVolume;

    @NotNull(message = "{car.drive.notNull}")
    private DriveType driveType;

    @NotNull(message = "{car.trans.notNull}")
    private Transmission transmission;

    @NotNull(message = "{car.fuel.notNull}")
    private FuelType fuelType;
}
