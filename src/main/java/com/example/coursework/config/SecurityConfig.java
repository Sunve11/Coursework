package com.example.coursework.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Настройка Spring Security:
 *  - публичные страницы: главная, автопарк, вход, регистрация и
 *    подтверждение email по ссылке из письма (/verify);
 *  - /manager/** — менеджер и администратор;
 *  - /admin/**   — только администратор;
 *  - /rentals/** и /my-rentals — клиент (и администратор для проверки работы);
 *  - собственная страница входа /login, выход через POST /logout.
 *
 * Аутентификация настраивается автоматически: UserService реализует
 * UserDetailsService (пользователи берутся из БД), а пароли сравниваются
 * через BCrypt-кодировщик из BeanConfig.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/cars", "/login", "/register", "/verify", "/403", "/error",
                                        "/css/**", "/js/**", "/img/**", "/favicon.ico").permitAll()
                        .requestMatchers("/manager/**").hasAnyRole("MANAGER", "ADMIN")
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/rentals/**", "/my-rentals").hasAnyRole("CLIENT", "ADMIN")
                        .requestMatchers("/profile/**").hasAnyRole("CLIENT", "MANAGER", "ADMIN")
                        .requestMatchers("/export/my-rentals.*").hasAnyRole("CLIENT", "ADMIN")
                        .requestMatchers("/export/**").hasAnyRole("MANAGER", "ADMIN")
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", false)
                        // Неактивированный аккаунт — отдельное понятное сообщение
                        .failureHandler((request, response, exception) -> {
                            if (exception instanceof DisabledException) {
                                response.sendRedirect("/login?disabled=true");
                            } else {
                                response.sendRedirect("/login?error=true");
                            }
                        })
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/?logout=true")
                        .permitAll())
                .exceptionHandling(ex -> ex.accessDeniedPage("/403"));
        return http.build();
    }
}
