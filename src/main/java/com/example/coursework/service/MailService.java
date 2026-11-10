package com.example.coursework.service;

import com.example.coursework.util.Messages;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Отправка писем через SMTP (JavaMailSender).
 * Если учётные данные почты не заданы (MAIL_USERNAME/MAIL_PASSWORD),
 * сервис сообщает о том, что не настроен, и регистрация работает
 * без подтверждения — это удобно для локальной разработки.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MailService {

    private final JavaMailSender mailSender;
    private final Messages messages;

    @Value("${spring.mail.username:}")
    private String from;

    @Value("${spring.mail.password:}")
    private String password;

    /** true, если заданы и логин, и пароль почтового ящика-отправителя. */
    public boolean isConfigured() {
        return from != null && !from.isBlank()
                && password != null && !password.isBlank();
    }

    /**
     * Отправляет письмо со ссылкой подтверждения регистрации.
     * Ошибки доставки (неверный пароль, проблемы SMTP) пробрасываются
     * вызывающему коду — регистрация при этом откатывается.
     */
    public void sendVerificationLink(String to, String link) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject(messages.get("mail.verification.subject"));
        message.setText(messages.get("mail.verification.text", link));
        mailSender.send(message);
        log.info("Verification email sent to {}", to);
    }
}
