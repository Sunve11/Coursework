package com.example.coursework.service;

import com.example.coursework.dto.RegistrationDto;
import com.example.coursework.exception.BusinessRuleException;
import com.example.coursework.exception.NotFoundException;
import com.example.coursework.model.Role;
import com.example.coursework.model.User;
import com.example.coursework.repository.RentalRepository;
import com.example.coursework.repository.UserRepository;
import com.example.coursework.util.Messages;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Работа с пользователями: регистрация, смена роли, удаление,
 * а также интеграция со Spring Security (UserDetailsService).
 * Вход в систему выполняется по имени пользователя или по email.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final RentalRepository rentalRepository;
    private final PasswordEncoder passwordEncoder;
    private final Messages messages;
    private final MailService mailService;
    private final VerificationService verificationService;

    /**
     * Spring Security вызывает этот метод при аутентификации на форме входа.
     * В поле логина можно ввести как имя пользователя, так и email.
     * Учетная запись с неподтверждённым email (enabled = false) не пускается.
     */
    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        String normalized = login == null ? "" : login.trim();
        User user = userRepository.findByUsername(normalized)
                .or(() -> userRepository.findByEmail(normalized.toLowerCase()))
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + normalized));
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .roles(user.getRole().name())
                // Неактивны только записи с явным false; NULL (старые базы) считаем подтверждёнными
                .disabled(Boolean.FALSE.equals(user.getEnabled()))
                .build();
    }

    @Transactional
    public User register(RegistrationDto dto) {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new BusinessRuleException(messages.get("biz.passwords.different"));
        }
        if (userRepository.existsByEmail(normalizeEmail(dto.getEmail()))) {
            throw new BusinessRuleException(messages.get("biz.email.taken"));
        }
        User user = createUser(dto.getUsername(), dto.getEmail(), dto.getPassword(), Role.CLIENT);
        user.setEnabled(false); // до подтверждения по ссылке из письма

        if (mailService.isConfigured()) {
            String link = verificationService.createLink(user);
            try {
                mailService.sendVerificationLink(user.getEmail(), link);
            } catch (MailException e) {
                log.error("Failed to send verification email to {}", user.getEmail(), e);
                // RuntimeException -> транзакция откатится, запись не создастся
                throw new BusinessRuleException(messages.get("biz.email.sendFailed"));
            }
        } else {
            // Почта не настроена (локальная разработка): подтверждение не требуется
            user.setEnabled(true);
            log.warn("Mail is not configured — user '{}' registered without email verification", user.getUsername());
        }
        return user;
    }

    @Transactional
    public User createUser(String username, String email, String rawPassword, Role role) {
        if (userRepository.existsByUsername(username)) {
            throw new BusinessRuleException(messages.get("biz.username.taken"));
        }
        String normalizedEmail = normalizeEmail(email);
        if (normalizedEmail != null && userRepository.existsByEmail(normalizedEmail)) {
            throw new BusinessRuleException(messages.get("biz.email.taken"));
        }
        User user = userRepository.save(User.builder()
                .username(username)
                .email(normalizedEmail)
                .password(passwordEncoder.encode(rawPassword))
                .role(role)
                .enabled(true) // демо-администраторы и менеджеры создаются сразу активными
                .build());
        log.info("Created user '{}' ({}) with role {}", username, normalizedEmail, role);
        return user;
    }

    /** Выставляет demo-адреса учётным записям, созданным до появления email. */
    @Transactional
    public void setEmailIfMissing(String username, String email) {
        userRepository.findByUsername(username).ifPresent(user -> {
            if (user.getEmail() == null || user.getEmail().isBlank()) {
                user.setEmail(normalizeEmail(email));
            }
        });
    }

    /** Смена email в личном кабинете: уникальность, исключая саму учётную запись. */
    @Transactional
    public void updateEmail(Long userId, String newEmail) {
        User user = getUser(userId);
        String normalized = normalizeEmail(newEmail);
        userRepository.findByEmail(normalized)
                .filter(other -> !other.getId().equals(userId))
                .ifPresent(other -> {
                    throw new BusinessRuleException(messages.get("biz.email.taken"));
                });
        user.setEmail(normalized);
        log.info("Email of user '{}' changed to {}", user.getUsername(), normalized);
    }

    /** Смена пароля в личном кабинете с проверкой текущего пароля. */
    @Transactional
    public void changePassword(Long userId, String oldRaw, String newRaw) {
        User user = getUser(userId);
        if (!passwordEncoder.matches(oldRaw, user.getPassword())) {
            throw new BusinessRuleException(messages.get("biz.password.oldWrong"));
        }
        user.setPassword(passwordEncoder.encode(newRaw));
        log.info("Password changed for user '{}'", user.getUsername());
    }

    /** Контактный телефон менеджера для клиентов (первый указанный). */
    @Transactional(readOnly = true)
    public Optional<String> getManagerPhone() {
        return userRepository.findPhonesByRole(Role.MANAGER).stream().findFirst();
    }

    /** Смена контактного телефона в личном кабинете. */
    @Transactional
    public void updatePhone(Long userId, String phone) {
        User user = getUser(userId);
        user.setPhone(phone == null ? null : phone.trim());
        log.info("Phone updated for user '{}': {}", user.getUsername(), user.getPhone());
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public User getByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException(messages.get("error.user.notFound")));
    }

    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(normalizeEmail(email));
    }

    @Transactional
    public void changeRole(Long userId, Role newRole, String currentUsername) {
        User user = getUser(userId);
        if (user.getUsername().equals(currentUsername)) {
            throw new BusinessRuleException(messages.get("biz.self.role"));
        }
        user.setRole(newRole);
        log.info("Role of user '{}' changed to {}", user.getUsername(), newRole);
    }

    @Transactional
    public void delete(Long userId, String currentUsername) {
        User user = getUser(userId);
        if (user.getUsername().equals(currentUsername)) {
            throw new BusinessRuleException(messages.get("biz.self.delete"));
        }
        if (rentalRepository.existsByClientId(userId)) {
            throw new BusinessRuleException(messages.get("biz.user.hasRentals"));
        }
        userRepository.delete(user);
        log.info("User '{}' deleted", user.getUsername());
    }

    private User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(messages.get("error.user.notFound")));
    }

    private static String normalizeEmail(String email) {
        if (email == null) {
            return null;
        }
        String normalized = email.trim().toLowerCase();
        return normalized.isBlank() ? null : normalized;
    }
}
