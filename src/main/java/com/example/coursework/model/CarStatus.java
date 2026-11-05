package com.example.coursework.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Состояние автомобиля в автопарке.
 * Человекочитаемые названия статусов берутся из файлов локализации
 * по ключу car.status.<ИМЯ_КОНСТАНТЫ>.
 */
@Getter
@RequiredArgsConstructor
public enum CarStatus {

    AVAILABLE("success"),
    RENTED("danger"),
    IN_REPAIR("warning");

    /** Имя цвета Bootstrap 5 для бейджа статуса. */
    private final String cssClass;
}
