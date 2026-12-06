package com.example.coursework.repository;

import com.example.coursework.model.VerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Доступ к токенам подтверждения email (Spring Data JPA).
 * CRUD-методы сгенерированы фреймворком; свой метод — поиск токена по значению.
 */
@Repository
public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Long> {

    Optional<VerificationToken> findByToken(String token);
}
