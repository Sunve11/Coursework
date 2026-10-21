package com.example.coursework.exception;

/**
 * Нарушено бизнес-правило предметной области
 * (аренда занятого автомобиля, удаление записи с зависимостями и т.п.).
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
