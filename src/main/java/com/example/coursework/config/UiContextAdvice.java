package com.example.coursework.config;

import com.example.coursework.service.MailService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Передаёт в каждый шаблон служебные данные:
 *  - currentUrl — текущий адрес без параметра lang (для переключателя RU/EN);
 *  - mailEnabled — настроена ли отправка писем (от этого зависит подсказка
 *    про письмо подтверждения на форме регистрации).
 */
@ControllerAdvice
@RequiredArgsConstructor
public class UiContextAdvice {

    private final MailService mailService;

    @ModelAttribute("currentUrl")
    public String currentUrl(HttpServletRequest request) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromPath(request.getRequestURI());
        String query = request.getQueryString();
        if (query != null) {
            for (String param : query.split("&")) {
                if (!param.isBlank() && !param.startsWith("lang=")) {
                    builder.query(param);
                }
            }
        }
        return builder.build().toUriString();
    }

    @ModelAttribute("mailEnabled")
    public boolean mailEnabled() {
        return mailService.isConfigured();
    }
}
