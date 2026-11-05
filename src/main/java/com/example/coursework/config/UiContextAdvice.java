package com.example.coursework.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Передаёт в каждый шаблон текущий адрес страницы без параметра lang —
 * используется переключателем языка RU/EN, чтобы сохранить путь и
 * прочие параметры (например carId в форме аренды).
 */
@ControllerAdvice
public class UiContextAdvice {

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
}
