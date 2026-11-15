package com.example.coursework.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * Форма контактного телефона в личном кабинете.
 * Белорусский мобильный/городской номер в формате +375 (29) 123-45-67.
 */
@Data
public class PhoneUpdateDto {

    @NotBlank(message = "{prof.phone.notBlank}")
    @Pattern(regexp = "\\+375 \\(\\d{2}\\) \\d{3}-\\d{2}-\\d{2}", message = "{prof.phone.pattern}")
    private String phone;
}
