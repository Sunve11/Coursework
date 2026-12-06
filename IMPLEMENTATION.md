# Карта реализации: требования лабораторных работ

Справочник: **каждый пункт требований → файл проекта, где он реализован**.
Составлен как дополнение к [FILEMAP.md](FILEMAP.md) (что делает каждый файл) и
[DEFENSE.md](DEFENSE.md) (технологии и ответы на защите).

Обозначения: ✅ — реализовано, ⚠️ — реализовано частично / с оговоркой, ❌ — отсутствует.

**Как читать блоки «Где показать».** В конце каждого раздела есть таблица: файл, строка,
строка-ориентир для поиска (Ctrl+F) и действие, которым это показывают вживую.

- `java/…` — `src/main/java/com/example/coursework/…`; `res/…` — `src/main/resources/…`;
  `test/…` — `src/test/java/com/example/coursework/…`; остальные пути — от корня проекта.
- Номера строк сверены с кодом 06.12.2026. Если файл после этого менялся, откройте его
  и найдите ориентир поиском (Ctrl+F).

## Маршрут показа

Порядок примерно на 10–12 минут; в скобках — раздел, где перечислены файлы и строки.

1. **Терминал:** `docker compose up -d --build`, затем в Docker Desktop раскрыть проект `coursework` — три контейнера (раздел 10).
2. **Браузер:** [http://localhost:8080](http://localhost:8080) — главная и автопарк; переключить RU/EN в шапке (раздел 8).
3. **Браузер:** войти менеджером → «Аренды» → кнопки «Экспорт в Excel», «Экспорт в Word», «Резервная копия (.ser)» (разделы 5 и 7).
4. **Файл:** открыть скачанный `.ser` в HEX-редакторе — `AC ED` в начале, внутри имя `RentalSnapshot` (раздел 7; имя класса есть в файле, только когда в базе есть хотя бы одна аренда — при пустой базе файл содержит пустой список).
5. **Браузер:** ввести неверный госномер и телефон — сообщения валидации (раздел 9).
6. **Лог:** сменить телефон в личном кабинете и показать новую строку в `logs/app.log` (раздел 6).
7. **Терминал:** `git log --oneline`, `git branch -a`, `git remote -v` (раздел 1).
8. **IDE:** файлы с принципами ООП и паттернами (раздел 2).
9. **IDE:** `pom.xml`, папка `src/main/resources`, файлы документации (разделы 3–5).
10. **Браузер:** регистрация нового клиента → письмо → ссылка → вход (в конце документа).
11. **Терминал:** `.\mvnw.cmd test` — 9 тестов; `.\build-installer.ps1` — jar и `CarRent-0.0.1.exe` (раздел 10).
12. **GitHub (по желанию):** Actions → «Демо-сайт» → Run workflow → через 5–6 минут на вкладке Summary публичный адрес сайта (раздел 10).

Демо-аккаунты — `admin`, `manager`, `client`. В текущей рабочей базе у всех трёх пароль `1234`;
в свежесозданной базе инициализатор задаёт `admin123`, `manager123`, `client123` —
`java/config/DataInitializer.java:38`.

---

## 1. Система контроля версий, удалённый репозиторий, стратегия разработки ✅

| Что | Где | Пояснение |
|---|---|---|
| Git-репозиторий | `.git/` в корне проекта | Локальный репозиторий: 37+ коммитов, история полностью сохранена |
| Ветвление | ветки `master`, `feature/public-tunnel` | Стратегия: разработка в основной ветке `master`, крупные эксперименты — в отдельных ветках `feature/*` |
| История коммитов | `git log` | Осмысленные сообщения на русском: «Экспорт в Excel и Word (Apache POI)…», «Юнит-тесты бизнес-логики аренды…» — по коммиту видно, что изменилось |
| Сборка без установленного Maven | `mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties` | Maven Wrapper фиксирует версию сборщика для любого компьютера |
| Удалённый репозиторий | `origin` — адрес показывает `git remote -v` | ветка `master` отправлена на сервер командой `git push -u origin master`; после этого `git status` пишет «up to date with origin/master» |
| GitHub Actions | `.github/workflows/demo.yml` | автоматизация на сервере GitHub: workflow «Демо-сайт» запускается вручную и поднимает проект на время показа (подробно — раздел 10) |

> 💬 Стратегия разработки: небольшие атомарные коммиты по одному направлению, документы — отдельными коммитами, экспериментальные возможности — в ветке `feature/*`, после проверки — в `master`.

**Где показать**

| Что | Файл:строка | Ориентир (Ctrl+F) | Как показать |
|---|---|---|---|
| История и ветки | — | — | в терминале: `git log --oneline` (на 06.12.2026 — 45 коммитов), `git branch -a` (две локальные ветки и `origin/master`), `git remote -v` (адрес `origin`), `git status` («up to date with origin/master»); сам репозиторий — открыть в браузере |
| Секреты вне git | `.gitignore:39` | `.env` | файл `.env` лежит в папке проекта, но `git status` его не показывает |
| Результаты сборки вне git | `.gitignore:43` | `/logs/` | рядом — `/dist/` и `/.tools/` (строки 45–46) |
| Окончания строк | `.gitattributes:1` | `/mvnw text eol=lf` | у скрипта-обёртки всегда LF |
| Фиксированная версия Maven | `.mvn/wrapper/maven-wrapper.properties:3` | `distributionUrl=` | Maven скачивается сам, установка не нужна |
| Автоматизация на GitHub | `.github/workflows/demo.yml:13` | `workflow_dispatch:` | на GitHub: вкладка Actions → «Демо-сайт» — workflow запускается только кнопкой Run workflow |

## 2. Принципы ООП и паттерны проектирования ✅

| Принцип | Где реализован |
|---|---|
| **Абстракция** | Интерфейсы `repository/UserRepository`, `CarRepository`, `RentalRepository`, `CarPhotoRepository`, `VerificationTokenRepository` (Spring Data: CRUD описан именем метода, реализация скрыта); интерфейсы `PasswordEncoder`, `UserDetailsService`, `LocaleResolver`; перечисления `model/Role`, `CarStatus`, `RentalStatus`, `FuelType`, `Transmission`, `DriveType` — абстракции предметной области |
| **Инкапсуляция** | Все сущности (`model/*.java`) — приватные поля + доступ только через Lombok-геттеры/сеттеры; бизнес-правила только в `service/*`: с базой контроллеры работают через сервисы (единственное исключение — `controller/ProfileController` читает статистику личного кабинета напрямую через `RentalRepository`; это чтение без бизнес-правил); правила доступа в одном месте — `config/SecurityConfig` |
| **Наследование** | `exception/BusinessRuleException` и `exception/NotFoundException` расширяют `RuntimeException`; `UserService implements UserDetailsService`; `CookieAppLocaleResolver implements LocaleResolver`; `WebConfig implements WebMvcConfigurer` |
| **Полиморфизм** | В `config/BeanConfig` за интерфейс `PasswordEncoder` подставляется `BCryptPasswordEncoder` — можно заменить на другой алгоритм, не трогая `UserService`; `@Override` в `UserService.loadUserByUsername`, `CookieAppLocaleResolver.resolveLocale`; выбор обработчика по типу исключения в `GlobalExceptionHandler` |

**Где показать — принципы**

| Принцип | Файл:строка | Ориентир (Ctrl+F) | Как показать |
|---|---|---|---|
| Наследование | `java/exception/BusinessRuleException.java:7` | `extends RuntimeException` | своё исключение — подкласс стандартного |
| Абстракция (интерфейс) | `java/repository/UserRepository.java:13` | `public interface UserRepository extends JpaRepository` | интерфейс без реализации: CRUD генерирует Spring Data, свои методы заданы только сигнатурами |
| Абстракция (перечисление) | `java/model/Role.java:13` | `public enum Role` | роль — тип предметной области, а не строка |
| Инкапсуляция | `java/model/User.java:41` | `private Long id;` | все поля сущности приватные (строки 41–82) |
| Инкапсуляция | `java/model/User.java:32` | `@Getter` | доступ только через методы; `@Setter` — следующая строка |
| Наследование | `java/service/UserService.java:32` | `implements UserDetailsService` | класс проекта реализует интерфейс Spring Security |
| Наследование | `java/config/CookieAppLocaleResolver.java:16` | `implements LocaleResolver` | свой резолвер языка вместо штатного |
| Наследование | `java/config/WebConfig.java:18` | `implements WebMvcConfigurer` | настройка MVC через интерфейс-расширение |
| Полиморфизм | `java/config/BeanConfig.java:16` | `public PasswordEncoder passwordEncoder()` | метод объявляет интерфейс `PasswordEncoder` |
| Полиморфизм | `java/config/BeanConfig.java:17` | `return new BCryptPasswordEncoder();` | …а создаёт конкретный класс: алгоритм меняется в одной строке |
| Полиморфизм | `java/service/UserService.java:46` | `@Override` | переопределение `loadUserByUsername` (следующая строка) |
| Полиморфизм | `java/exception/GlobalExceptionHandler.java:40` | `@ExceptionHandler(BusinessRuleException.class)` | для исключения каждого типа вызывается свой метод (строки 27, 34, 40, 48) |

| Паттерн | Где |
|---|---|
| MVC | `controller/` → `service/` → `repository/` → `templates/` (Thymeleaf) |
| Dependency Injection / IoC | весь проект: зависимости через конструкторы — Lombok `@RequiredArgsConstructor`; единственное исключение — `exception/GlobalExceptionHandler`, где конструктор написан вручную |
| Factory | `@Bean`-фабрики: `BeanConfig.passwordEncoder()`, `WebConfig.localeResolver()` |
| Builder | Lombok `@Builder`: `model/User`, `Car`, `Rental`, `CarPhoto`, `VerificationToken` |
| DTO | `dto/RegistrationDto`, `RentalDto`, `CarDto` и др. — формы отделены от сущностей |
| Repository | Spring Data JPA: пять интерфейсов в `repository/` |
| Singleton | все Spring-бины (по умолчанию один экземпляр на контекст) |
| Front Controller | DispatcherServlet: все запросы проходят через него к контроллерам |
| Chain of Responsibility | цепочка фильтров Spring Security (`SecurityFilterChain` в `SecurityConfig`) |
| ControllerAdvice | `exception/GlobalExceptionHandler` — единый перехват ошибок всех контроллеров |
| Strategy | `PasswordEncoder`, `MessageSource`, `LocaleResolver` — взаимозаменяемые алгоритмы |

**Где показать — паттерны** (по одному конкретному месту на паттерн)

| Паттерн | Файл:строка | Ориентир (Ctrl+F) | Как показать |
|---|---|---|---|
| MVC: контроллер | `java/controller/RentalController.java:29` | `private final RentalService rentalService;` | контроллер держит только сервисы — к репозиториям не обращается (единственное исключение в проекте — `ProfileController`, см. таблицу принципов выше) |
| MVC: сервис | `java/service/RentalService.java:35` | `private final RentalRepository rentalRepository;` | к репозиторию обращается только сервис |
| MVC: представление | `res/templates/my-rentals.html:43` | `th:each="rental : ${rentals}"` | шаблон только читает данные модели |
| Dependency Injection | `java/service/UserService.java:31` | `@RequiredArgsConstructor` | внедрение через конструктор: зависимости — `private final` (строки 34–39) |
| Factory | `java/config/WebConfig.java:21` | `public LocaleResolver localeResolver()` | `@Bean`-метод (строка 20) создаёт и отдаёт объект |
| Builder | `java/service/UserService.java:98` | `User.builder()` | построение объекта цепочкой; аннотация — `java/model/User.java:34` (`@Builder`) |
| DTO | `java/dto/RegistrationDto.java:16` | `@NotBlank(message = "{reg.username.notBlank}")` | форма отделена от сущности `User` |
| Repository | `java/repository/RentalRepository.java:22` | `findAllByOrderByStartDateDesc();` | метод задан только именем — SQL генерирует Spring Data |
| Singleton | `java/service/UserService.java:30` | `@Service` | бин — один экземпляр на контекст; сам механизм внутри Spring, файла в проекте нет |
| Front Controller | `java/controller/AuthController.java:30` | `@GetMapping("/login")` | все запросы принимает `DispatcherServlet` (класс фреймворка, файла в проекте нет) и передаёт в метод контроллера |
| Chain of Responsibility | `java/config/SecurityConfig.java:28` | `public SecurityFilterChain securityFilterChain(` | цепочка фильтров Spring Security; правила доступа — строки 31–39 |
| ControllerAdvice | `java/exception/GlobalExceptionHandler.java:18` | `@ControllerAdvice` | один обработчик исключений на все контроллеры |
| Strategy | `java/config/BeanConfig.java:16` | `public PasswordEncoder passwordEncoder()` | одна точка кода работает с любой реализацией `PasswordEncoder` |

## 3. Средства ведения документации ✅ / ⚠️

| Документ | Содержание |
|---|---|
| `README.md` | обзор проекта, запуск в Docker, демо-учётки, тесты, демонстрация на сервере GitHub |
| `BUILD.md` | пошаговая сборка/запуск, переменные `.env`, типичные проблемы |
| `FILEMAP.md` | пофайловый справочник проекта |
| `DEFENSE.md` | конспект для защиты: архитектура, технологии, сценарии |
| `IMPLEMENTATION.md` | этот файл — соответствие требованиям |
| `.env.example` | документация секретов проекта |
| Javadoc-комментарии | в каждом из 48 классов основного кода есть блоки `/** … */`: у 45 — над самим классом (назначение), в `repository/CarRepository`, `RentalRepository`, `UserRepository` — над методами с запросами; ключевые методы сервисов и контроллеров тоже описаны |
| Комментарии в конфигах | `docker-compose.yml`, `Dockerfile`, `application.properties`, `.env` — пояснения к каждой настройке |
| ⚠️ Чего нет | автоматически генерируемой Javadoc-страницы (`mvn javadoc:javadoc` не запускался); CHANGELOG ведётся через сообщения коммитов |

**Где показать**

| Документ | Файл:строка | Ориентир (Ctrl+F) | Как показать |
|---|---|---|---|
| README | `README.md:7` | `## Запуск в Docker (рекомендуется)` | обзор проекта: запуск, установщик, демо-учётки, тесты |
| Инструкция сборки | `BUILD.md:18` | `## 2. Сборка и запуск` | разделы 7–8 — логи и установщик |
| Справочник файлов | `FILEMAP.md:11` | `## 1. Корень проекта` | каждый файл проекта и его назначение |
| Конспект защиты | `DEFENSE.md:361` | `## 13. Вероятные вопросы преподавателя` | вопросы-ответы |
| Этот документ | `IMPLEMENTATION.md:1` | `# Карта реализации: требования лабораторных работ` | требования → файлы → места |
| Шаблон секретов | `.env.example:8` | `MAIL_USERNAME=your.mailbox@gmail.com` | документация настроек: что заполнить и зачем |
| Javadoc класса | `java/service/UserService.java:24` | `/**` | комментарий с назначением класса (строки 24–28) |
| Комментарий у настройки | `docker-compose.yml:10` | `# база создаётся автоматически при старте` | пояснение прямо в конфигурации |
| Объяснение настройки | `res/application.properties:55` | `spring.messages.fallback-to-system-locale=false` | над настройкой — зачем она (строки 52–54) |

## 4. Ресурсы приложения ✅

| Ресурс | Где | Объём |
|---|---|---|
| Конфигурация | `src/main/resources/application.properties` | подключение БД, JPA, почта, локализация, порт |
| Локализационные словари | `messages.properties`, `messages_ru.properties`, `messages_en.properties` | по 249 ключей в каждом |
| Стили | `static/css/style.css` | карточки, таблицы, формы |
| Изображения | `static/img/cars/*.svg` | 16 SVG: 12 машин, два салона (`interior-1`, `interior-2`), экстерьер (`exterior-2`) и заглушка (`placeholder`) |
| Шаблоны страниц | `templates/*.html` | 15 шаблонов страниц + фрагмент каркаса `fragments/header.html`: каталог, аренды, кабинет, ошибки |
| Тестовые ресурсы | `src/test/resources/application-test.properties` | H2-база для тестов |

**Где показать**

| Ресурс | Файл:строка | Ориентир (Ctrl+F) | Как показать |
|---|---|---|---|
| Конфигурация | `res/application.properties:6` | `spring.datasource.url=` | весь файл — 63 строки с комментариями: БД, JPA, Thymeleaf, почта, локализация, логирование |
| Словарь RU | `res/messages.properties:11` | `export.binary=` | базовый словарь, 249 ключей |
| Словарь EN | `res/messages_en.properties:11` | `export.binary=Binary backup (.ser)` | те же ключи на английском |
| Стили | — | — | файл `res/static/css/style.css` — 43 строки поверх Bootstrap |
| Изображения | — | — | 16 SVG в папке `res/static/img/cars/`: 12 машин, два салона, экстерьер, заглушка |
| Каркас страниц | `res/templates/fragments/header.html:3` | `xmlns:sec=` | общие head, меню и подвал |
| Страница из каркаса | `res/templates/my-rentals.html:5` | `th:replace="~{fragments/header :: navbar}"` | страница подключает каркас одной строкой |
| Ресурсы тестов | `src/test/resources/application-test.properties:7` | `jdbc:h2:mem:testdb` | профиль test: база H2 в памяти |

## 5. Пользовательские библиотеки ✅ / ⚠️

| Библиотека | Подключение | Использование |
|---|---|---|
| Apache POI 5.3.0 | `pom.xml` → `poi-ooxml` | `service/ExportService`: генерация XLSX/DOCX-отчётов |
| Lombok | `pom.xml` (annotationProcessorPaths настроен) | 33 файла: `@Slf4j`, `@RequiredArgsConstructor`, `@Builder`, `@Data` |
| thymeleaf-extras-springsecurity6 | `pom.xml` | `sec:authorize` в шаблонах |
| PostgreSQL JDBC driver | `pom.xml` (runtime) | подключение к БД |
| H2 | `pom.xml` (test) | база для юнит-тестов |
| Собственные утилиты | `util/Messages` (обёртка MessageSource), `config/CookieAppLocaleResolver` (свой резолвер языка) | написаны вручную — не из коробки |
| ⚠️ Свои jar-библиотеки | — | Собственных подключаемых jar-библиотек (своих `.jar`) в проекте нет — весь собственный код лежит в `src/` |

**Где показать**

| Библиотека | Файл:строка | Ориентир (Ctrl+F) | Как показать |
|---|---|---|---|
| Apache POI | `pom.xml:76` | `<artifactId>poi-ooxml</artifactId>` | подключение; версия `5.3.0` — следующая строка |
| Apache POI: Excel | `java/service/ExportService.java:88` | `new XSSFWorkbook()` | создание книги Excel |
| Apache POI: Word | `java/service/ExportService.java:208` | `new XWPFDocument()` | создание документа Word |
| Lombok | `pom.xml:90` | `<artifactId>lombok</artifactId>` | подключение; обработчик аннотаций — строка 144 |
| Lombok: применение | `java/dto/RentalSnapshot.java:26` | `@Data` | геттеры, `equals`, `toString` без кода; ниже `@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor` |
| thymeleaf-extras | `pom.xml:46` | `<artifactId>thymeleaf-extras-springsecurity6</artifactId>` | подключение |
| thymeleaf-extras: применение | `res/templates/fragments/header.html:25` | `sec:authorize="hasRole('CLIENT')"` | пункт меню виден только клиенту |
| PostgreSQL JDBC | `pom.xml:83` | `<artifactId>postgresql</artifactId>` | драйвер, область видимости `runtime` — следующая строка |
| H2 | `pom.xml:105` | `<artifactId>h2</artifactId>` | база для тестов, область видимости `test` |
| Своя утилита | `java/util/Messages.java:19` | `public String get(String key, Object... args)` | написан в проекте — обёртка над `MessageSource` |
| Свой класс | `java/config/CookieAppLocaleResolver.java:24` | `public Locale resolveLocale(` | написан в проекте вместо штатного резолвера |

Живой шаг: войти менеджером → «Аренды» → «Экспорт в Excel» и «Экспорт в Word» — оба файла построены POI.

## 6. Журналирование ✅

| Что | Где |
|---|---|
| Аннотация `@Slf4j` (Lombok → SLF4J + Logback) | 7 файлов: `UserService` (8 событий), `RentalService` (5), `DataInitializer`, `GlobalExceptionHandler`, `VerificationService`, `CarService`, `MailService` |
| Уровень логирования | `application.properties`: `logging.level.com.example.coursework=INFO` |
| Файловый лог | `application.properties`: `logging.file.name=logs/app.log` — Logback пишет журнал в файл и одновременно в консоль; ротация средствами Spring Boot (файл до 10 МБ, архивы 7 дней) |
| Где лежит файл | Docker: папка `logs` в корне проекта (том `./logs:/app/logs` в `docker-compose.yml`); jar и установленное приложение: `logs/app.log` рядом с местом запуска |
| Просмотр консоли | `docker compose logs -f app` (stdout контейнера → Docker Desktop → вкладка Logs) |
| Что логируется | создание/удаление пользователей, смена email/пароля/роли, отправка письма, подтверждение токена, бизнес-нарушения (`log.warn`), необработанные ошибки со stack trace (`log.error`) |
| Лог тестов | отдельно, чтобы не смешиваться с журналом приложения: `src/test/resources/application-test.properties` → `target/test.log` |

**Где показать**

| Что | Файл:строка | Ориентир (Ctrl+F) | Как показать |
|---|---|---|---|
| Логгер в классе | `java/service/UserService.java:29` | `@Slf4j` | создаёт поле `log`; всего 7 файлов — все перечислены ниже |
| Логгер в классе | `java/config/DataInitializer.java:27` | `@Slf4j` | |
| Логгер в классе | `java/exception/GlobalExceptionHandler.java:17` | `@Slf4j` | |
| Логгер в классе | `java/service/MailService.java:18` | `@Slf4j` | |
| Логгер в классе | `java/service/RentalService.java:30` | `@Slf4j` | |
| Логгер в классе | `java/service/VerificationService.java:20` | `@Slf4j` | |
| Логгер в классе | `java/service/CarService.java:28` | `@Slf4j` | |
| Уровень INFO | `res/application.properties:58` | `logging.level.com.example.coursework=INFO` | какие события попадают в журнал |
| Файловый лог | `res/application.properties:63` | `logging.file.name=logs/app.log` | одна настройка — журнал пишется и в файл, и в консоль |
| Папка на хосте | `docker-compose.yml:78` | `- ./logs:/app/logs` | файл появляется в проекте: `logs/app.log` |
| Событие INFO | `java/service/UserService.java:155` | `log.info("Phone updated for user '{}': {}",` | обычное событие |
| Предупреждение WARN | `java/exception/GlobalExceptionHandler.java:43` | `log.warn("Business rule violated: {}", e.getMessage());` | нарушено бизнес-правило |
| Ошибка ERROR | `java/exception/GlobalExceptionHandler.java:50` | `log.error("Unexpected error", e);` | ошибка со stack trace |
| Лог тестов отдельно | `src/test/resources/application-test.properties:18` | `logging.file.name=target/test.log` | тесты не смешиваются с журналом приложения |

Живой шаг: войти любым аккаунтом → «Личный кабинет» → «Контактный телефон» → сохранить номер →
в `logs/app.log` появляется строка `Phone updated for user …`; в терминале `docker compose logs -f app` — та же строка.

## 7. Сериализация ✅ / ⚠️ / ❌

| Вид | Статус | Пояснение |
|---|---|---|
| Двоичная (Java Serialization) | ✅ демонстрация | `dto/RentalSnapshot` — `implements Serializable`, `serialVersionUID`; запись через `ObjectOutputStream` (`toBytes`), чтение через `ObjectInputStream` (`fromBytes`). Выгрузка: `GET /export/rentals.ser` (`ExportService.rentalsBinary`, `ExportController.allRentalsBinary`), кнопка «Резервная копия (.ser)» в `templates/manager/rentals.html`. Тесты: `dto/RentalSnapshotTest`, `service/ExportServiceBinaryTest`. Для работы системы не требуется |
| XML | ⚠️ | Прямого XML-парсинга (JAXB/DOM) в коде нет; но экспортируемые отчёты `ExportService` (XLSX и DOCX) — это форматы **OOXML**: файл — zip-архив из XML-частей, т.е. XML-сериализация отчётов выполнена библиотекой POI |
| JSON | ❌ | REST/JSON-эндпоинтов в приложении нет (оно серверно-шаблонное: Thymeleaf отдаёт HTML); Jackson присутствует на classpath как зависимость starter-webmvc, но в коде напрямую не вызывается |
| SOAP | ❌ | SOAP-сервисов нет |
| Что есть вместо | ✅ | ОРМ-сериализация доменной модели в реляционную БД (Hibernate/JPA) + OOXML-отчёты (см. выше) + HTML-рендеринг через Thymeleaf |

**Где показать — двоичная сериализация**

| Что | Файл:строка | Ориентир (Ctrl+F) | Как показать |
|---|---|---|---|
| Класс сериализуем | `java/dto/RentalSnapshot.java:30` | `implements Serializable` | без этого интерфейса `ObjectOutputStream` выбросит `NotSerializableException` |
| Версия класса | `java/dto/RentalSnapshot.java:37` | `serialVersionUID = 1L` | другая версия в файле даёт `InvalidClassException` |
| Запись: метод | `java/dto/RentalSnapshot.java:50` | `public static byte[] toBytes(` | сериализация списка (строки 50–55) |
| Запись: поток | `java/dto/RentalSnapshot.java:52` | `new ObjectOutputStream(` | поток двоичной записи |
| Запись: объект | `java/dto/RentalSnapshot.java:53` | `out.writeObject(snapshots);` | объект пишется целиком |
| Чтение: метод | `java/dto/RentalSnapshot.java:65` | `public static List<RentalSnapshot> fromBytes(` | десериализация |
| Чтение: поток | `java/dto/RentalSnapshot.java:66` | `new ObjectInputStream(` | поток двоичного чтения |
| Чтение: объект | `java/dto/RentalSnapshot.java:67` | `in.readObject()` | объект восстанавливается |
| Сущности → снимки | `java/service/ExportService.java:78` | `public byte[] rentalsBinary(` | сущности `Rental` превращаются в снимки и записываются |
| Копирование полей | `java/service/ExportService.java:257` | `private RentalSnapshot snapshot(` | поля сущности → поля снимка |
| Адрес выгрузки | `java/controller/ExportController.java:59` | `@GetMapping("/export/rentals.ser")` | URL, по которому скачивается файл |
| Тип файла | `java/controller/ExportController.java:78` | `filename.endsWith(".ser")` | MIME-тип `application/octet-stream` |
| Кнопка | `res/templates/manager/rentals.html:16` | `th:href="@{/export/rentals.ser}"` | «Резервная копия (.ser)» на странице «Аренды» |
| Тест: круговая проверка | `test/dto/RentalSnapshotTest.java:23` | `void writeAndReadBackKeepsData()` | записали → прочитали → данные совпали |
| Тест: сигнатура формата | `test/dto/RentalSnapshotTest.java:41` | `assertEquals(0xACED0005,` | первые байты потока — `AC ED 00 05` |
| Тест: сущности | `test/service/ExportServiceBinaryTest.java:27` | `void rentalsAreSerializedWithTheirData()` | поля сущности попадают в файл |

Живой шаг: войти менеджером → «Аренды» → «Резервная копия (.ser)» → открыть скачанный файл в HEX-редакторе:
первые байты `AC ED 00 05`, внутри читается имя класса `RentalSnapshot`. Если аренд в базе нет,
файл содержит пустой список и имени класса в нём не будет — сначала оформите заявку клиентом.

**Где показать — XML**

| Что | Файл:строка | Ориентир (Ctrl+F) | Как показать |
|---|---|---|---|
| XLSX = ZIP с XML | `java/service/ExportService.java:88` | `new XSSFWorkbook()` | скачанный `.xlsx` переименовать в `.zip` и открыть: внутри `xl/worksheets/sheet1.xml` |
| DOCX = ZIP с XML | `java/service/ExportService.java:208` | `new XWPFDocument()` | то же для `.docx`: внутри `word/document.xml` |

JSON и SOAP в проекте нет — показывать нечего.

## 8. Локализация и интернационализация ✅ / ⚠️

| Что | Где |
|---|---|
| Словари RU/EN | `messages.properties` (база, русский), `messages_ru.properties`, `messages_en.properties` — по 249 ключей |
| Выбор языка | параметр `?lang=ru\|en` (`WebConfig`: `LocaleChangeInterceptor`) |
| Запоминание выбора | cookie `app_lang` на год — собственный `config/CookieAppLocaleResolver` (написан вручную, т.к. в Spring 7 у стандартного изменился API) |
| Переключатель в интерфейсе | `templates/fragments/header.html`: ссылки RU/EN в шапке |
| Получение строк в Java | `util/Messages` — обёртка над `MessageSource` с подстановкой текущей локали |
| Данные пользователя | письма подтверждения локализуются на языке, активном при регистрации (`MailService.sendVerificationLink`) |
| Docker-специфика | `spring.messages.fallback-to-system-locale=false` — чтобы внутри контейнера системная локаль `en` не подменяла русский |
| ⚠️ Ограничения | два языка (ru/en); содержимое БД (марки машин, названия комплектаций) не переводится — хранится как есть |

**Где показать**

| Что | Файл:строка | Ориентир (Ctrl+F) | Как показать |
|---|---|---|---|
| Словарь RU (базовый) | `res/messages.properties:11` | `export.binary=` | 249 ключей |
| Словарь EN | `res/messages_en.properties:11` | `export.binary=Binary backup (.ser)` | те же ключи на английском |
| Ссылка RU в шапке | `res/templates/fragments/header.html:44` | `th:href="@{${currentUrl}(lang='ru')}"` | переключатель языка |
| Ссылка EN в шапке | `res/templates/fragments/header.html:48` | `th:href="@{${currentUrl}(lang='en')}"` | |
| Параметр адреса | `java/config/WebConfig.java:28` | `interceptor.setParamName("lang");` | язык берётся из `?lang=` |
| Регистрация перехватчика | `java/config/WebConfig.java:33` | `public void addInterceptors(` | перехватчик применяется ко всем запросам |
| Имя cookie | `java/config/CookieAppLocaleResolver.java:18` | `COOKIE_NAME = "app_lang"` | выбор запоминается на год (строка 21) |
| Выбор локали | `java/config/CookieAppLocaleResolver.java:24` | `public Locale resolveLocale(` | порядок: параметр → cookie → русский |
| Запись cookie | `java/config/CookieAppLocaleResolver.java:44` | `new Cookie(COOKIE_NAME, locale.toLanguageTag())` | |
| Текст в Java-коде | `java/util/Messages.java:19` | `public String get(String key, Object... args)` | строка по ключу на языке запроса |
| Локализованное письмо | `java/service/MailService.java:47` | `mail.verification.subject` | тема письма — из словаря |
| Сообщение валидации | `java/dto/PhoneUpdateDto.java:14` | `{prof.phone.notBlank}` | ошибка формы задаётся ключом словаря |
| Защита в контейнере | `res/application.properties:55` | `spring.messages.fallback-to-system-locale=false` | иначе в Docker русский подменялся английским |

Живой шаг: на любой странице нажать EN в шапке — все тексты сменяются, адрес получает `?lang=en`;
при переходе на другие страницы язык сохраняется (cookie `app_lang`).

## 9. Обработка текста и регулярные выражения ✅

| Регулярное выражение | Где | Что проверяет |
|---|---|---|
| `\d{4} [ABEIKMHOPCTX]{2}-[1-7]` | `dto/CarDto` (`@Pattern`) | белорусский формат госномера: 4 цифры, 2 буквы, серия 1–7 |
| `[a-zA-Z0-9_]+` | `dto/RegistrationDto` (`@Pattern`) | логин — только латиница, цифры, подчёркивание |
| `\+375 \(\d{2}\) \d{3}-\d{2}-\d{2}` | `dto/PhoneUpdateDto` (`@Pattern`) | телефон в формате `+375 (29) 123-45-67` |

Обработка текста в коде: нормализация email (`trim().toLowerCase()` — `UserService.normalizeEmail`),
генерация токена (`UUID.randomUUID().toString().replace("-", "")` — `VerificationService`),
сборка галереи (`String.join("\n", …)` — `DataInitializer`), проверка совпадения паролей (`Objects.equals` — `AuthController`).
Проверки выполняются Bean Validation (`spring-boot-starter-validation`) при привязке форм `@Valid`.

**Где показать**

| Что проверяет | Файл:строка | Ориентир (Ctrl+F) | Как показать |
|---|---|---|---|
| Госномер | `java/dto/CarDto.java:53` | `@Pattern(regexp = "\\d{4} [ABEIKMHOPCTX]{2}-[1-7]",` | менеджер → «Автопарк (управление)» → «Добавить» → ввести `123 AB-1` → сообщение об ошибке |
| Сообщение о госномере | `res/messages.properties:218` | `car.plate.pattern=` | текст ошибки (RU) |
| Логин | `java/dto/RegistrationDto.java:18` | `@Pattern(regexp = "[a-zA-Z0-9_]+",` | регистрация → логин `иван иванов` → «Допустимы только латинские буквы…» |
| Сообщение о логине | `res/messages.properties:204` | `reg.username.pattern=` | |
| Телефон | `java/dto/PhoneUpdateDto.java:15` | `@Pattern(regexp = "\\+375 \\(\\d{2}\\) \\d{3}-\\d{2}-\\d{2}",` | личный кабинет → телефон `80291234567` → «Формат: +375 (29) 123-45-67» |
| Сообщение о телефоне | `res/messages.properties:292` | `prof.phone.pattern=` | |
| Email | `java/dto/EmailUpdateDto.java:15` | `@Email(message = "{reg.email.invalid}")` | проверка адреса готовым ограничением |
| Число в диапазоне | `java/dto/CarDto.java:39` | `@Min(value = 1980, message = "{car.year.range}")` | и `@Max` на следующей строке |
| Включение валидации | `java/controller/AuthController.java:49` | `public String register(@Valid @ModelAttribute("registrationDto") RegistrationDto dto,` | `@Valid` запускает проверки формы |
| Обработка текста: email | `java/service/UserService.java:207` | `String normalized = email.trim().toLowerCase();` | пробелы обрезаются, регистр приводится к нижнему |
| Обработка текста: токен | `java/service/VerificationService.java:34` | `UUID.randomUUID().toString().replace("-", "");` | из UUID удаляются дефисы |
| Обработка текста: склейка | `java/config/DataInitializer.java:108` | `dto.setExtraPhotoUrls(String.join("\n", gallery));` | список склеивается в текст через перевод строки |
| Обработка текста: сравнение | `java/controller/AuthController.java:55` | `if (!Objects.equals(dto.getPassword(), dto.getConfirmPassword())) {` | пароль и подтверждение совпадают? |

Страница добавления машины — `/manager/cars/new`.

## 10. Развертывание, установочный пакет, Docker ✅

| Что | Где | Пояснение |
|---|---|---|
| Установочный пакет | Docker-образ `coursework-app` | собирается из исходников одной командой; переносится на любую машину с Docker |
| Многоступенчатая сборка | `Dockerfile` | этап 1: Maven собирает jar (`maven:3.9-eclipse-temurin-21`); этап 2: в финальный образ входит только JRE + jar (`eclipse-temurin:25-jre`) — образ лёгкий, без исходников |
| Оркестрация | `docker-compose.yml` | три сервиса: `db` (PostgreSQL 18), `app` (Spring Boot), `pgadmin` (веб-интерфейс БД) |
| Порядок старта | `depends_on: condition: service_healthy` + healthcheck `pg_isready` | приложение стартует только после готовности БД |
| Сохранность данных | docker-том `pgdata` | данные БД переживают пересоздание контейнеров |
| Исключения из сборки | `.dockerignore` | `target/`, `.git/`, `.idea/`, `logs/`, `dist/`, `.tools/` не попадают в контекст |
| Секреты | `.env` (не в git) | пароль SMTP, адреса сайта; шаблон — `.env.example` |
| Запуск | `docker compose up -d --build` | сайт :8080, БД :5432, pgAdmin :5050 |
| Готовый jar | `target/Coursework-0.0.1-SNAPSHOT.jar` (после `mvnw package`) | исполняемый: `java -jar`, нужна Java 21+ |
| Установщик exe | `dist\installer\CarRent-0.0.1.exe` | `build-installer.ps1`: `jpackage --type exe` — приложение и урезанная JRE (jlink) в одном файле, ярлыки в «Пуске» и на рабочем столе |
| Версия без установки | `dist\app-image\CarRent\CarRent.exe` | `.\build-installer.ps1 -Portable`: запускается без установки и без прав администратора |
| Запуск на сервере GitHub | `.github/workflows/demo.yml` (GitHub Actions) | по кнопке: на сервере GitHub поднимаются база и приложение (тот же compose), туннель cloudflared открывает сайт по адресу `https://…trycloudflare.com` на 15–180 минут; база каждый раз новая |
| ⚠️ Ограничения | exe, Docker и демо на GitHub | Установщик ставится с правами администратора; приложению в любом варианте нужна доступная PostgreSQL с базой `carrental` и свободный порт 8080; демо на сервере GitHub — временный показ, а не хостинг: одна задача живёт не дольше 6 часов |

**Где показать**

| Что | Файл:строка | Ориентир (Ctrl+F) | Как показать |
|---|---|---|---|
| Этап сборки | `Dockerfile:2` | `FROM maven:3.9-eclipse-temurin-21 AS build` | первый этап: Maven + JDK |
| Слой зависимостей | `Dockerfile:7` | `COPY pom.xml .` | зависимости качаются отдельным слоем и кешируются |
| Сборка jar в контейнере | `Dockerfile:12` | `RUN mvn -B -q package -DskipTests` | |
| Этап запуска | `Dockerfile:17` | `FROM eclipse-temurin:25-jre` | второй этап: только JRE |
| Перенос jar | `Dockerfile:19` | `COPY --from=build /workspace/target/*.jar app.jar` | из первого этапа во второй |
| Запуск | `Dockerfile:21` | `ENTRYPOINT ["java", "-jar", "app.jar"]` | |
| Сервис БД | `docker-compose.yml:7` | `image: postgres:18-alpine` | |
| Том для данных | `docker-compose.yml:23` | `- pgdata:/var/lib/postgresql` | данные переживают пересоздание контейнера |
| Проверка готовности БД | `docker-compose.yml:26` | `pg_isready -U postgres -d carrental` | healthcheck |
| Порядок старта | `docker-compose.yml:57` | `condition: service_healthy` | приложение ждёт готовности БД |
| Подключение к БД | `docker-compose.yml:60` | `SPRING_DATASOURCE_URL: jdbc:postgresql://db:5432/carrental` | `db` — имя сервиса в сети Compose |
| Порт сайта | `docker-compose.yml:74` | `- "8080:8080"` | |
| pgAdmin | `docker-compose.yml:43` | `./pgadmin-servers.json:/pgadmin4/servers.json:ro` | веб-интерфейс БД: [http://localhost:5050](http://localhost:5050) |
| Что не попадает в образ | `.dockerignore:2` | `target/` | весь файл — 9 исключений |
| Секреты | `.env.example:8` | `MAIL_USERNAME=your.mailbox@gmail.com` | шаблон; сам `.env` в git не попадает |
| Установщик: jar | `build-installer.ps1:39` | `mvnw.cmd` | шаг 1 — сборка jar |
| Установщик: модули JRE | `build-installer.ps1:81` | `jdk.xml.dom,jdk.crypto.ec` | какие модули Java войдут в установщик |
| Установщик: exe | `build-installer.ps1:99` | `--type exe` | шаг 2 — `jpackage` собирает установщик |
| Версия без установки | `build-installer.ps1:104` | `--type app-image` | ключ `-Portable` |
| Запуск вручную | `.github/workflows/demo.yml:13` | `workflow_dispatch:` | workflow запускается только кнопкой Run workflow |
| База на сервере | `.github/workflows/demo.yml:55` | `run: docker compose up -d db` | тот же compose, что и на компьютере |
| Скачивание туннеля | `.github/workflows/demo.yml:84` | `curl -fsSL -o cloudflared` | cloudflared берётся из официального репозитория Cloudflare |
| Туннель | `.github/workflows/demo.yml:92` | `./cloudflared tunnel --url http://localhost:8080` | публичный адрес появляется в логе туннеля; до 6 попыток |
| Запасной туннель | `.github/workflows/demo.yml:112` | `-R0:localhost:8080 a.pinggy.io` | если Cloudflare не выдал адрес — Pinggy (живёт 60 минут) |
| Ссылки в письмах | `.github/workflows/demo.yml:136` | `echo "APP_BASE_URL=$url" >> "$GITHUB_ENV"` | адрес туннеля передаётся в приложение — это `app.base-url` |
| Приложение | `.github/workflows/demo.yml:140` | `run: docker compose up -d --build app` | образ собирается на сервере GitHub |
| Сводка с адресом | `.github/workflows/demo.yml:178` | `} >> "$GITHUB_STEP_SUMMARY"` | адрес сайта — на вкладке Summary запуска |
| Удержание | `.github/workflows/demo.yml:184` | `MINUTES * 60` | сайт держится указанное число минут |

После сборки появляются: `target/Coursework-0.0.1-SNAPSHOT.jar` (jar),
`dist/installer/CarRent-0.0.1.exe` (установщик), `dist/app-image/CarRent/CarRent.exe` (версия без установки).

Живой шаг: `docker compose up -d --build` → в Docker Desktop проект `coursework` с тремя контейнерами;
`docker compose logs -f app`; `.\mvnw.cmd package` — собрать jar; `.\build-installer.ps1` — собрать установщик.
На сервере GitHub: Actions → «Демо-сайт» → Run workflow → публичный адрес на вкладке Summary.

---

## Подтверждение почты: полный сценарий и файлы

**Участники:** `templates/register.html` → `controller/AuthController` → `service/UserService` →
`service/VerificationService` → `model/VerificationToken` → `repository/VerificationTokenRepository` →
`service/MailService` → `templates/login.html` → `config/SecurityConfig`.

**Где показать — по шагам сценария**

| Шаг | Файл:строка | Ориентир (Ctrl+F) | Что здесь происходит |
|---|---|---|---|
| 1 | `res/templates/register.html:15` | `th:action="@{/register}"` | форма регистрации |
| 1 | `java/controller/AuthController.java:48` | `@PostMapping("/register")` | приём формы |
| 1 | `java/controller/AuthController.java:67` | `userService.register(dto);` | передача в сервис |
| 2 | `java/service/UserService.java:62` | `public User register(RegistrationDto dto) {` | регистрация |
| 2 | `java/service/UserService.java:70` | `user.setEnabled(false);` | учётка создаётся неактивной |
| 2 | `java/service/UserService.java:101` | `.password(passwordEncoder.encode(rawPassword))` | хранится BCrypt-хэш, не пароль |
| 3 | `java/service/UserService.java:72` | `if (mailService.isConfigured()) {` | почта настроена? |
| 3 | `java/service/VerificationService.java:33` | `public String createLink(User user) {` | создание ссылки |
| 3 | `java/service/VerificationService.java:34` | `UUID.randomUUID().toString().replace("-", "");` | токен |
| 3 | `java/model/VerificationToken.java:38` | `VALID_HOURS = 24` | срок действия — сутки |
| 3 | `java/service/VerificationService.java:40` | `return baseUrl + "/verify?token=" + token;` | ссылка для письма |
| 3 | `java/service/MailService.java:43` | `public void sendVerificationLink(String to, String link) {` | письмо |
| 3 | `java/service/MailService.java:49` | `mailSender.send(message);` | отправка через SMTP |
| 3 | `res/messages.properties:241` | `mail.verification.subject=` | тема письма |
| 3 | `res/application.properties:36` | `spring.mail.host=` | настройки SMTP |
| 3 | `java/service/UserService.java:79` | `throw new BusinessRuleException(messages.get("biz.email.sendFailed"));` | письмо не ушло — регистрация откатывается |
| 4 | `java/service/UserService.java:57` | `.disabled(Boolean.FALSE.equals(user.getEnabled()))` | неактивный аккаунт не пускается |
| 4 | `java/config/SecurityConfig.java:45` | `if (exception instanceof DisabledException) {` | переход на `/login?disabled=true` |
| 4 | `res/templates/login.html:15` | `flash['disabled']` | жёлтое предупреждение |
| 5 | `java/controller/AuthController.java:36` | `@GetMapping("/verify")` | переход по ссылке из письма |
| 5 | `java/service/VerificationService.java:48` | `public boolean verify(String token) {` | проверка токена |
| 5 | `java/service/VerificationService.java:54` | `if (verificationToken.isExpired()) {` | срок истёк? |
| 5 | `java/service/VerificationService.java:60` | `user.setEnabled(true);` | активация |
| 5 | `res/templates/login.html:16` | `flash['verified']` | зелёное «Email подтверждён» |
| 6 | `java/service/UserService.java:47` | `public UserDetails loadUserByUsername(String login)` | вход по логину или email |

Живой шаг: зарегистрировать клиента на реальный ящик → открыть письмо → до перехода по ссылке попробовать
войти (жёлтое «Аккаунт не активирован») → перейти по ссылке → зелёное «Email подтверждён» → войти.

### Шаг 1. Регистрация
`templates/register.html` (POST `/register`) → `AuthController.register`:
проверка `@Valid` (логин/email/пароль по правилам из раздела 9), совпадение паролей,
уникальность логина и email → `UserService.register(dto)`.

### Шаг 2. Создание неподтверждённой учётной записи
`UserService.register`: пароль кодируется BCrypt (`passwordEncoder.encode`),
учётка сохраняется с `enabled = false` — вход пока запрещён.

### Шаг 3. Токен и письмо
Если почта настроена (`MailService.isConfigured()` — заданы `MAIL_USERNAME` и `MAIL_PASSWORD` в `.env`):
1. `VerificationService.createLink(user)` генерирует токен — UUID без дефисов (32 hex-символа),
   сохраняет его в таблицу `verification_tokens` с сроком **24 часа** (`model/VerificationToken.VALID_HOURS`);
2. собирает ссылку: `app.base-url + /verify?token=…` (адрес берётся из переменной `APP_BASE_URL` в `.env` —
   поэтому на новом устройстве ссылки в письмах ведут на правильный IP);
3. `MailService.sendVerificationLink(email, link)` отправляет письмо через SMTP (Gmail; порт и защита берутся из `.env` — сейчас 465/SSL, значения по умолчанию в `application.properties` и `docker-compose.yml` — 587/STARTTLS),
   тема и текст берутся из `messages.properties` (`mail.verification.subject`, `mail.verification.text`) на языке интерфейса регистрации.

**Откат при ошибке**: если SMTP не принял письмо — выбрасывается `BusinessRuleException`,
транзакция откатывается, аккаунт не создаётся (сообщение `biz.email.sendFailed`).

**Режим без почты**: если данные SMTP не заданы (локальная разработка) — аккаунт сразу `enabled = true`,
в лог пишется предупреждение (`log.warn` в `UserService.register`).

### Шаг 4. Попытка входа до подтверждения
`SecurityConfig.failureHandler`: Spring Security бросает `DisabledException`
(`UserService.loadUserByUsername` помечает пользователя disabled по `enabled = false`)
→ редирект на `/login?disabled=true` → жёлтое предупреждение в `templates/login.html` (`login.disabled`).

### Шаг 5. Переход по ссылке из письма
`GET /verify?token=…` → `AuthController.verify` → `VerificationService.verify(token)`:
- токен найден и не просрочен → `user.setEnabled(true)`, токен удаляется из таблицы,
  редирект на `/login?verified=true` — зелёное сообщение «Email подтверждён»;
- токен просрочен (прошло > 24 ч) → токен удаляется, редирект `/login?verifyFailed=true`;
- токен неизвестен → тот же экран с сообщением об ошибке.

### Шаг 6. Вход
Теперь `loadUserByUsername` пропускает пользователя — вход по логину **или** email.

**Исключение**: демо-администраторы (`admin`, `manager`, `client`) создаются `config/DataInitializer`
сразу `enabled = true` — подтверждение им не требуется. Для старых баз, где поле `enabled` NULL,
тоже считается подтверждённым (`Boolean.FALSE.equals(enabled)`).
