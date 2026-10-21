package com.example.coursework.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Глобальный обработчик исключений всех контроллеров.
 * Перехватывает ошибки сервисов и показывает пользователю
 * понятную страницу вместо стандартного stack trace.
 */
@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public String handleNotFound(NotFoundException e, Model model) {
        model.addAttribute("message", e.getMessage());
        return "error/404";
    }

    @ExceptionHandler(BusinessRuleException.class)
    public String handleBusinessRule(BusinessRuleException e, Model model) {
        log.warn("Нарушено бизнес-правило: {}", e.getMessage());
        model.addAttribute("message", e.getMessage());
        return "error/business";
    }

    @ExceptionHandler(Exception.class)
    public String handleUnexpected(Exception e, Model model) {
        log.error("Непредвиденная ошибка", e);
        model.addAttribute("message", "Произошла непредвиденная ошибка. Попробуйте позже или обратитесь к администратору.");
        return "error/500";
    }
}
