package com.example.coursework.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Форма регистрации нового клиента.
 */
@Data
public class RegistrationDto {

    @NotBlank(message = "Введите имя пользователя")
    @Size(min = 3, max = 50, message = "Имя пользователя должно содержать от 3 до 50 символов")
    @Pattern(regexp = "[a-zA-Z0-9_]+", message = "Допустимы только латинские буквы, цифры и знак подчёркивания")
    private String username;

    @NotBlank(message = "Введите пароль")
    @Size(min = 4, max = 72, message = "Пароль должен содержать от 4 до 72 символов")
    private String password;

    @NotBlank(message = "Повторите пароль")
    private String confirmPassword;
}
