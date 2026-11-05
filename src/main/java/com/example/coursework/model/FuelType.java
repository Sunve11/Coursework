package com.example.coursework.model;

/**
 * Тип топлива автомобиля.
 * Названия берутся из файлов локализации по ключу car.fuel.<ИМЯ_КОНСТАНТЫ>.
 */
public enum FuelType {

    /** Бензин. */
    PETROL,

    /** Дизель. */
    DIESEL,

    /** Гибрид (ДВС + электромотор). */
    HYBRID,

    /** Полностью электрический. */
    ELECTRIC
}
