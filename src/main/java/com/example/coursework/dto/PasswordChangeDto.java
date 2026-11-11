package com.example.coursework.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Форма смены пароля в личном кабинете: проверяется текущий пароль,
 * новый и его подтверждение.
 */
@Data
public class PasswordChangeDto {

    @NotBlank(message = "{prof.oldPassword.notBlank}")
    private String oldPassword;

    @NotBlank(message = "{reg.password.notBlank}")
    @Size(min = 4, max = 72, message = "{reg.password.size}")
    private String newPassword;

    @NotBlank(message = "{prof.confirm.notBlank}")
    private String confirmPassword;
}
