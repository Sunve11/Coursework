package com.example.coursework.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Жизненный цикл аренды:
 * PENDING (заявка клиента) -> ACTIVE (подтверждена менеджером) -> COMPLETED,
 * либо CANCELLED на любом из этапов до завершения.
 * Названия статусов берутся из файлов локализации
 * по ключу rental.status.<ИМЯ_КОНСТАНТЫ>.
 */
@Getter
@RequiredArgsConstructor
public enum RentalStatus {

    PENDING("warning"),
    ACTIVE("info"),
    COMPLETED("secondary"),
    CANCELLED("danger");

    /** Имя цвета Bootstrap 5 для бейджа статуса. */
    private final String cssClass;
}
