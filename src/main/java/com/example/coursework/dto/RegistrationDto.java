package com.example.coursework.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Форма регистрации нового клиента. После регистрации вход возможен
 * и по имени пользователя, и по email.
 */
@Data
public class RegistrationDto {

    @NotBlank(message = "{reg.username.notBlank}")
    @Size(min = 3, max = 50, message = "{reg.username.size}")
    @Pattern(regexp = "[a-zA-Z0-9_]+", message = "{reg.username.pattern}")
    private String username;

    @NotBlank(message = "{reg.email.notBlank}")
    @Size(max = 100, message = "{reg.email.size}")
    @Email(message = "{reg.email.invalid}")
    private String email;

    @NotBlank(message = "{reg.password.notBlank}")
    @Size(min = 4, max = 72, message = "{reg.password.size}")
    private String password;

    @NotBlank(message = "{reg.confirm.notBlank}")
    private String confirmPassword;
}
