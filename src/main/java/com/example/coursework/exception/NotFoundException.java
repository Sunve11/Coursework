package com.example.coursework.exception;

/**
 * Запрашиваемая сущность не найдена (код 404).
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
