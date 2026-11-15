package com.example.coursework.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;

import java.math.BigDecimal;

/**
 * Пользователь системы (клиент, менеджер или администратор).
 * Таблица названа "users", потому что "user" — зарезервированное слово SQL.
 */
@Entity
@Table(name = "users", uniqueConstraints = {
        @UniqueConstraint(name = "uk_users_username", columnNames = "username"),
        @UniqueConstraint(name = "uk_users_email", columnNames = "email")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    /** Хранится только BCrypt-хэш пароля, никогда не в открытом виде. */
    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    /**
     * Email для входа (клиенты могут входить по email вместо имени).
     * Хранится в нижнем регистре; у служебных записей может отсутствовать.
     */
    @Column(length = 100)
    private String email;

    /**
     * Контактный телефон (заполняется в личном кабинете): менеджер звонит
     * по нему для подтверждения заявок.
     */
    @Column(length = 30)
    private String phone;

    /**
     * Подтвердил ли пользователь email. При регистрации через форму
     * выставляется в false до перехода по ссылке из письма. Для записей,
     * созданных в старых базах (NULL), трактуется как подтверждённый.
     */
    @Column(name = "enabled")
    private Boolean enabled;

    /**
     * Дата регистрации. Для записей, созданных до появления поля,
     * в базе будет NULL — интерфейс показывает прочерк.
     */
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDate createdAt;
}
