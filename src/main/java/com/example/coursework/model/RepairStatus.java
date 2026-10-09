package com.example.coursework.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Состояние заявки на ремонт.
 */
@Getter
@RequiredArgsConstructor
public enum RepairStatus {

    NEW("Новая", "secondary"),
    IN_PROGRESS("В работе", "info"),
    DONE("Завершена", "success");

    /** Человекочитаемое название статуса. */
    private final String label;

    /** Имя цвета Bootstrap 5 для бейджа статуса. */
    private final String cssClass;
}
