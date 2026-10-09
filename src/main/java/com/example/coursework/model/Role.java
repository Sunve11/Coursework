package com.example.coursework.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Роли пользователей системы.
 * Названия констант совпадают с суффиксами ролей Spring Security
 * (hasRole("ADMIN") ~ authority ROLE_ADMIN).
 */
@Getter
@RequiredArgsConstructor
public enum Role {

    CLIENT("Клиент"),
    MANAGER("Менеджер"),
    ADMIN("Администратор");

    /** Человекочитаемое название для отображения в интерфейсе. */
    private final String label;
}
