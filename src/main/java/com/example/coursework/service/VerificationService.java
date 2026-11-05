package com.example.coursework.service;

import com.example.coursework.model.User;
import com.example.coursework.model.VerificationToken;
import com.example.coursework.repository.VerificationTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Токены подтверждения email: создание при регистрации и проверка
 * при переходе пользователя по ссылке /verify?token=...
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VerificationService {

    private final VerificationTokenRepository tokenRepository;

    /** Базовый адрес сайта для сборки ссылки из письма. */
    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    /** Создаёт токен и возвращает готовую ссылку подтверждения для письма. */
    @Transactional
    public String createLink(User user) {
        String token = UUID.randomUUID().toString().replace("-", "");
        tokenRepository.save(VerificationToken.builder()
                .token(token)
                .user(user)
                .expiresAt(Instant.now().plus(VerificationToken.VALID_HOURS, java.time.temporal.ChronoUnit.HOURS))
                .build());
        return baseUrl + "/verify?token=" + token;
    }

    /**
     * Подтверждает email по токену: включает учётную запись и удаляет токен.
     * @return true, если токен найден и не просрочен
     */
    @Transactional
    public boolean verify(String token) {
        Optional<VerificationToken> found = tokenRepository.findByToken(token == null ? "" : token);
        if (found.isEmpty()) {
            return false;
        }
        VerificationToken verificationToken = found.get();
        if (verificationToken.isExpired()) {
            tokenRepository.delete(verificationToken);
            log.info("Expired verification token used for user {}", verificationToken.getUser().getUsername());
            return false;
        }
        User user = verificationToken.getUser();
        user.setEnabled(true);
        tokenRepository.delete(verificationToken);
        log.info("Email verified for user '{}'", user.getUsername());
        return true;
    }
}
