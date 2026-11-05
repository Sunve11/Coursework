package com.example.coursework.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Состояние заявки на ремонт.
 * Названия статусов берутся из файлов локализации
 * по ключу repair.status.<ИМЯ_КОНСТАНТЫ>.
 */
@Getter
@RequiredArgsConstructor
public enum RepairStatus {

    NEW("secondary"),
    IN_PROGRESS("info"),
    DONE("success");

    /** Имя цвета Bootstrap 5 для бейджа статуса. */
    private final String cssClass;
}
