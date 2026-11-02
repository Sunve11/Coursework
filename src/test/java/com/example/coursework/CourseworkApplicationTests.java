package com.example.coursework;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Проверка загрузки контекста приложения (сущности, репозитории, сервисы,
 * контроллеры, конфигурация безопасности).
 *
 * Тест выполняется с профилем "test" — на встроенной базе H2 в памяти
 * (src/test/resources/application-test.properties), поэтому
 * PostgreSQL для запуска тестов не требуется.
 */
@SpringBootTest
@ActiveProfiles("test")
class CourseworkApplicationTests {

    @Test
    void contextLoads() {
    }

}
