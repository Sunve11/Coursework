package com.example.coursework.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Форма создания заявки на ремонт.
 */
@Data
public class RepairRequestDto {

    @NotNull(message = "Выберите автомобиль")
    private Long carId;

    @NotBlank(message = "Опишите неисправность")
    @Size(max = 1000, message = "Описание не должно превышать 1000 символов")
    private String description;
}
