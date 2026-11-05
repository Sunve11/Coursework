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

    @NotNull(message = "{repair.car.notNull}")
    private Long carId;

    @NotBlank(message = "{repair.desc.notBlank}")
    @Size(max = 1000, message = "{repair.desc.size}")
    private String description;
}
