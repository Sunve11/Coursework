# CarRent — информационная система сервиса аренды автомобилей

Курсовой проект: веб-приложение на Spring Boot 4 (Java 21) с PostgreSQL.
Роли: клиент (оформление аренд), менеджер (автопарк, подтверждение аренд, ремонт),
администратор (пользователи и роли).

## Запуск в Docker (рекомендуется)

Требуется установленный Docker Desktop. Весь стек (PostgreSQL + приложение)
поднимается одной командой из корня проекта:

```bash
docker compose up -d --build
```

Первая сборка занимает 2–5 минут (в контейнер скачиваются Maven-зависимости),
повторные — быстрее за счёт кеша. После старта сайт доступен на
**http://localhost:8080**.

Полезные команды:

| Команда | Что делает |
|---|---|
| `docker compose up -d --build` | собрать и запустить стек в фоне |
| `docker compose logs -f app` | смотреть логи приложения |
| `docker compose ps` | состояние контейнеров |
| `docker compose down` | остановить стек |
| `docker compose down -v` | остановить и удалить данные БД |

Демо-данные (3 пользователя, 5 автомобилей) создаются автоматически при первом
старте, пока база пуста.

## Запуск из IDE (разработка)

1. Поднять только базу: `docker compose up -d db` (или использовать любой
   локальный PostgreSQL и создать базу `carrental`).
2. Запустить `CourseworkApplication` из IntelliJ IDEA.
3. Настройки подключения — в `src/main/resources/application.properties`
   (значения можно переопределить переменными окружения `SPRING_DATASOURCE_URL`,
   `POSTGRES_USER`, `POSTGRES_PASSWORD`).

## Установщик Windows

```powershell
.\build-installer.ps1
```

Скрипт собирает jar (Maven) и установщик `dist\installer\CarRent-<версия>.exe`
со встроенной JRE (`jpackage`), ключ `-Portable` — версию без установки.
Подробности — в [BUILD.md](BUILD.md), раздел 8.

## Демо-учётные записи

| Логин | Пароль | Роль |
|---|---|---|
| admin | admin123 | Администратор |
| manager | manager123 | Менеджер |
| client | client123 | Клиент |

Новые клиенты регистрируются сами на странице «Регистрация».

## Тесты

```bash
mvnw test
```

Тесты выполняются на встроенной базе H2 в памяти (профиль `test`),
PostgreSQL не требуется.

## Технологии

Java 21, Spring Boot 4.1 (Web MVC, Data JPA, Security, Validation),
Thymeleaf + Bootstrap 5, PostgreSQL, Lombok, Spring Boot DevTools,
Docker / Docker Compose.
