package com.example.coursework.repository;

import com.example.coursework.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    /** Телефоны менеджеров по порядку — первый используется как контакт для клиентов. */
    @Query("select u.phone from User u where u.role = :role and u.phone is not null and u.phone <> '' order by u.id")
    List<String> findPhonesByRole(@Param("role") com.example.coursework.model.Role role);
}
