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

    CLIENT,
    MANAGER,
    ADMIN
}
