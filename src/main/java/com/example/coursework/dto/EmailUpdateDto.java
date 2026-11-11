package com.example.coursework.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Форма смены email в личном кабинете.
 */
@Data
public class EmailUpdateDto {

    @NotBlank(message = "{prof.email.notBlank}")
    @Email(message = "{reg.email.invalid}")
    @Size(max = 100, message = "{reg.email.size}")
    private String email;
}
