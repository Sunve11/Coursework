package com.example.coursework.service;

import com.example.coursework.dto.RegistrationDto;
import com.example.coursework.exception.BusinessRuleException;
import com.example.coursework.exception.NotFoundException;
import com.example.coursework.model.Role;
import com.example.coursework.model.User;
import com.example.coursework.repository.RentalRepository;
import com.example.coursework.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Работа с пользователями: регистрация, смена роли, удаление,
 * а также интеграция со Spring Security (UserDetailsService).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final RentalRepository rentalRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Spring Security вызывает этот метод при аутентификации на форме входа.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден: " + username));
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .build();
    }

    @Transactional
    public User register(RegistrationDto dto) {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new BusinessRuleException("Пароли не совпадают");
        }
        return createUser(dto.getUsername(), dto.getPassword(), Role.CLIENT);
    }

    @Transactional
    public User createUser(String username, String rawPassword, Role role) {
        if (userRepository.existsByUsername(username)) {
            throw new BusinessRuleException("Имя пользователя уже занято");
        }
        User user = userRepository.save(User.builder()
                .username(username)
                .password(passwordEncoder.encode(rawPassword))
                .role(role)
                .build());
        log.info("Создан пользователь '{}' с ролью {}", username, role);
        return user;
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public User getByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));
    }

    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Transactional
    public void changeRole(Long userId, Role newRole, String currentUsername) {
        User user = getUser(userId);
        if (user.getUsername().equals(currentUsername)) {
            throw new BusinessRuleException("Нельзя изменять роль собственной учётной записи");
        }
        user.setRole(newRole);
        log.info("Роль пользователя '{}' изменена на {}", user.getUsername(), newRole);
    }

    @Transactional
    public void delete(Long userId, String currentUsername) {
        User user = getUser(userId);
        if (user.getUsername().equals(currentUsername)) {
            throw new BusinessRuleException("Нельзя удалить собственную учётную запись");
        }
        if (rentalRepository.existsByClientId(userId)) {
            throw new BusinessRuleException("Нельзя удалить пользователя, за которым закреплены аренды");
        }
        userRepository.delete(user);
        log.info("Пользователь '{}' удалён", user.getUsername());
    }

    private User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));
    }
}
