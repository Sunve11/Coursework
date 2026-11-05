package com.example.coursework.util;

import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

/**
 * Удобная обёртка над MessageSource: возвращает сообщение на текущем
 * языке запроса (задаётся параметром ?lang= и хранится в cookie).
 * Если ключ не найден, возвращается сам ключ — приложение не падает.
 */
@Component
@RequiredArgsConstructor
public class Messages {

    private final MessageSource messageSource;

    public String get(String key, Object... args) {
        return messageSource.getMessage(key, args, key, LocaleContextHolder.getLocale());
    }
}
