package com.example.coursework.config;

import com.example.coursework.service.MailService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.HashMap;
import java.util.Map;

/**
 * Передаёт в каждый шаблон служебные данные:
 *  - currentUrl — текущий адрес без параметра lang (для переключателя RU/EN);
 *  - flash — параметры запроса (уведомления вида ?saved=true): в Thymeleaf 3.1
 *    доступ к объекту param из шаблонов убран, поэтому прокидываем вручную;
 *  - mailEnabled — настроена ли отправка писем (от этого зависит подсказка
 *    про письмо подтверждения на форме регистрации).
 */
@ControllerAdvice
@RequiredArgsConstructor
public class UiContextAdvice {

    private final MailService mailService;

    @ModelAttribute("flash")
    public Map<String, String> flash(HttpServletRequest request) {
        Map<String, String> params = new HashMap<>();
        request.getParameterMap().forEach((key, values) -> params.put(key, values[0]));
        return params;
    }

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
