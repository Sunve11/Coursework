package com.example.coursework.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Жизненный цикл аренды:
 * PENDING (заявка клиента) -> ACTIVE (подтверждена менеджером) -> COMPLETED,
 * либо CANCELLED на любом из этапов до завершения.
 */
@Getter
@RequiredArgsConstructor
public enum RentalStatus {

    PENDING("Ожидает подтверждения", "warning"),
    ACTIVE("Активна", "info"),
    COMPLETED("Завершена", "secondary"),
    CANCELLED("Отменена", "danger");

    /** Человекочитаемое название статуса. */
    private final String label;

    /** Имя цвета Bootstrap 5 для бейджа статуса. */
    private final String cssClass;
}
