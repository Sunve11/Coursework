package com.example.coursework.config;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.LocaleResolver;

import java.util.Locale;
import java.util.Set;

/**
 * Простой резолвер локали на cookie: выбранный язык (?lang=ru|en)
 * запоминается в cookie "app_lang" и используется при следующих запросах.
 * По умолчанию — русский.
 */
public class CookieAppLocaleResolver implements LocaleResolver {

    public static final String COOKIE_NAME = "app_lang";
    private static final Locale DEFAULT_LOCALE = Locale.forLanguageTag("ru");
    private static final Set<String> SUPPORTED = Set.of("ru", "en");
    private static final int COOKIE_MAX_AGE_SECONDS = 365 * 24 * 60 * 60;

    @Override
    public Locale resolveLocale(HttpServletRequest request) {
        // Язык из ?lang= текущего запроса — чтобы страница переключалась сразу,
        // а не только со следующего запроса (после записи cookie интерцептором)
        String langParam = request.getParameter("lang");
        if (langParam != null && SUPPORTED.contains(langParam)) {
            return Locale.forLanguageTag(langParam);
        }
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (COOKIE_NAME.equals(cookie.getName())) {
                    return Locale.forLanguageTag(cookie.getValue());
                }
            }
        }
        return DEFAULT_LOCALE;
    }

    @Override
    public void setLocale(HttpServletRequest request, HttpServletResponse response, Locale locale) {
        Cookie cookie = new Cookie(COOKIE_NAME, locale.toLanguageTag());
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setMaxAge(COOKIE_MAX_AGE_SECONDS);
        response.addCookie(cookie);
    }
}
