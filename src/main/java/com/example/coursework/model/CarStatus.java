package com.example.coursework.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Состояние автомобиля в автопарке.
 */
@Getter
@RequiredArgsConstructor
public enum CarStatus {

    AVAILABLE("Свободна", "success"),
    RENTED("Арендована", "danger"),
    IN_REPAIR("В ремонте", "warning");

    /** Человекочитаемое название статуса. */
    private final String label;

    /** Имя цвета Bootstrap 5 для бейджа статуса. */
    private final String cssClass;
}
