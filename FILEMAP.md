# Каталог файлов проекта CarRent

Справочник: **каждый файл проекта и его пояснение**. Сгруппировано по папкам;
у основных файлов в конце — заметка 💬 «Сказать на защите».

Тематическое описание архитектуры, технологий и сценариев — в [DEFENSE.md](DEFENSE.md),
инструкция по сборке — в [BUILD.md](BUILD.md).

---

## 1. Корень проекта

### `pom.xml`
Объектная модель Maven. Родитель — `spring-boot-starter-parent:4.1.2`, Java 21.
Зависимости: `spring-boot-starter-webmvc` (Tomcat+MVC), `thymeleaf` + диалект
Spring Security, `data-jpa` (Hibernate 7), `security`, `validation`, `mail`,
`poi-ooxml:5.3.0` (Excel/Word), `postgresql` (драйвер), `lombok` (аннотации),
`devtools` (перезагрузка), `h2` (test scope). Плагин компилятора настроен с
annotationProcessorPaths для Lombok.
> 💬 **Сказать на защите:** одна объектная модель описывает и зависимости, и сборку; версия родителя управляет версиями всех библиотек.

### `Dockerfile`
Многоступенчатая сборка: этап 1 — `maven:3.9-eclipse-temurin-21` (зависимости
отдельным слоем для кеша → `mvn package`); этап 2 — `eclipse-temurin:25-jre`,
только JRE и jar, `EXPOSE 8080`. JRE 25 выбрана после отладки: Java 21 в
контейнере получала сброс TLS к Gmail SMTP.
> 💬 **Сказать на защите:** финальный образ лёгкий — без Maven и исходников; jar собирается воспроизводимо внутри Docker.

### `docker-compose.yml`
Оркестрация: `db` (postgres:18-alpine, healthcheck `pg_isready`, том `pgdata`
на `/var/lib/postgresql` — схема 18+), `app` (сборка из Dockerfile, порт 8080,
`TZ=Europe/Minsk`, env из `.env`; папка `./logs` проброшена в `/app/logs` —
файловый лог приложения на хосте), `pgadmin` (веб-доступ к БД, только
localhost:5050; сервер БД регистрируется из `pgadmin-servers.json`).
Приложение стартует после `service_healthy` БД.
> 💬 **Сказать на защите:** одна команда поднимает БД, приложение и pgAdmin; порядок старта гарантирует healthcheck, а секреты приходят из `.env`.

### `.env` / `.env.example`
Секреты вне git (`.env` в `.gitignore`): пароль почты приложения, SMTP-хост/порт,
адрес сайта (`APP_BASE_URL` — откуда ссылки в письмах).
### `.dockerignore`
Исключения из контекста сборки: `target/`, `.git/`, `.idea/`, `logs/`, `dist/`,
`.tools/` — быстрее сборка, меньше образ.
### `.gitignore`
`target/`, `.idea/`, `.env` (секреты!), HELP.md, а также результаты сборки:
`logs/` (файловые логи), `dist/` (exe-установщик), `.tools/` (WiX).
### `pgadmin-servers.json`
Автоматическая регистрация сервера БД в pgAdmin (монтируется в контейнер
как `/pgadmin4/servers.json`): хост `db`, база `carrental`.
### `build-installer.ps1`
Сборка установщика Windows: `mvnw package` (jar) → `jpackage` (exe со
встроенной JRE); сам скачивает WiX Toolset в `.tools\wix`. Ключ `-Portable`
дополнительно собирает версию, запускаемую без установки.
### `.github/workflows/demo.yml`
GitHub Actions: демонстрационный запуск на сервере GitHub. По кнопке Run workflow
поднимаются база и приложение (тот же `docker-compose.yml`), а туннель cloudflared
открывает сайт по адресу `https://…trycloudflare.com` на 15–180 минут;
если Cloudflare не выдаёт адрес — запасной туннель Pinggy.
### `mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties`
Maven Wrapper: проект собирается фиксированной версией Maven без глобальной
установки.
### `README.md`
Обзор проекта: запуск в Docker и из IDE, установщик Windows, демо-учётки,
демонстрация на сервере GitHub через туннель cloudflared.
### `BUILD.md`
Подробная инструкция сборки контейнеров: команды, переменные `.env`, сборка
при переключении веток, типовые ошибки (занятый порт, миграция NOT NULL),
сборка jar и exe-установщика.
### `DEFENSE.md`
Конспект защиты по темам: архитектура, слои, технологии, вопросы-ответы.
### `IMPLEMENTATION.md`
Карта «требование → файл»: где реализованы контроль версий, ООП, журналирование,
сериализация, локализация, RegEx, развёртывание; отдельный раздел — подтверждение почты.
В конце каждого раздела — «Где показать»: файл, строка, ориентир для поиска и живой шаг;
в начале — маршрут показа.
### `start-public.bat`
Запуск туннеля cloudflared для публичного доступа (ветка
`feature/public-tunnel`). На `master` тот же способ оформлен как workflow
GitHub Actions (`.github/workflows/demo.yml`).
### `HELP.md`
Служебный файл Spring Initializr, игнорируется git.

---

## 2. Точка входа

### `src/main/java/.../CourseworkApplication.java`
`@SpringBootApplication` + `main`. Автоконфигурация включает Tomcat, JPA,
Security, Thymeleaf по найденным зависимостям; сканирует компоненты пакета.
> 💬 **Сказать на защите:** одна аннотация заменяет десятки строк XML-конфигурации — инфраструктура собирается автоматически.

---

## 3. `config/` — конфигурация

### `SecurityConfig.java`
`@EnableWebSecurity`, бин `SecurityFilterChain`. Таблица доступов: публичные
страницы permitAll; `/manager/**` — MANAGER+ADMIN; `/admin/**` — ADMIN;
`/profile/**` — CLIENT+MANAGER+ADMIN; `/export/my-rentals.*` — CLIENT+ADMIN;
`/export/**` — MANAGER+ADMIN. `formLogin` со своей страницей и
`failureHandler`, различающим неверный пароль и неподтверждённый email
(`DisabledException`). Выход — POST `/logout` (CSRF).
> 💬 **Сказать на защите:** доступ разграничен декларативно по URL-шаблонам и трём ролям; страницы ошибок входа различаются по причине.

### `BeanConfig.java`
Бин `PasswordEncoder` — BCrypt: необратимый хэш с солью.
> 💬 **Сказать на защите:** пароль в БД — только хэш; у одинаковых паролей хэши разные из-за соли.

### `WebConfig.java`
`WebMvcConfigurer`: регистрирует `LocaleChangeInterceptor` (параметр `?lang=`)
и резолвер локали.
> 💬 **Сказать на защите:** переключение языка — один параметр запроса, interceptor меняет локаль на лету.

### `CookieAppLocaleResolver.java`
Собственный `LocaleResolver`: читает cookie `app_lang`, поддерживает `?lang=`
мгновенно, по умолчанию — русский. Написан вручную, т.к. в Spring 7 у
стандартного `CookieLocaleResolver` изменился API.
> 💬 **Сказать на защите:** выбор языка сохраняется между визитами в cookie и работает для текущего же запроса.

### `UiContextAdvice.java`
`@ControllerAdvice`: в модель каждого рендера кладутся `currentUrl` (адрес без
`lang` — для переключателя), карта `flash` (параметры `?saved=true` →
уведомления) и `mailEnabled`. Нужен, т.к. Thymeleaf 3.1 убрал объект `param`.
> 💬 **Сказать на защите:** общий совет избавляет каждый контроллер от дублирования служебных данных для шаблонов.

### `DataInitializer.java`
`CommandLineRunner`: 3 демо-аккаунта + 12 машин (номер 1111 AB-4, год,
комплектация, характеристики, фото, галерея). Машины ищутся по марке+модели —
идемпотентно, id сохраняются.
> 💬 **Сказать на защите:** инициализатор можно запускать сколько угодно раз — он только дополняет недостающее.

---

## 4. `controller/` — веб-слой

### `HomeController.java`
`GET /` — главная: счётчики, список свободных машин, `busyCarIds` (кто в
аренде сегодня).
### `CarController.java`
`GET /cars?q=` — каталог с поиском по марке/модели/номеру.
### `AuthController.java`
`GET /login`, `GET/POST /register` — регистрация клиента: `@Valid` DTO,
проверка уникальности username и email, редирект на вход.
### `RentalController.java`
`GET /rentals/new?carId=` (форма), `POST /rentals` (создание заявки),
`GET /my-rentals` (список + телефон менеджера), `POST /rentals/{id}/cancel`.
Паттерн: `@Valid` → при ошибке форма с сообщениями → при успехе redirect с
flash-параметром.
### `ProfileController.java`
Личный кабинет: `GET /profile` (профиль, статистика, три формы), `POST
/profile/email`, `/profile/phone`, `/profile/password`. Метод
`fillProfileData` всегда кладёт в модель **оба** DTO — иначе вторая форма без
объекта ломает `#fields.hasErrors`.
> 💬 **Сказать на защите:** классическая ловушка двух форм на странице решена добавлением обоих объектов в модель на всех путях рендера.
### `ManagerController.java`
Панель менеджера: CRUD машин (`/manager/cars*`), подтверждение/завершение/
отклонение аренд (`/manager/rentals*`).
### `AdminController.java`
`/admin/users` — список, смена роли, удаление пользователя.
### `ExportController.java`
Семь эндпоинтов скачивания: `/export/my-rentals.xlsx|.docx` (своё),
`/export/rentals.xlsx|.docx` (все аренды), `/export/rentals.ser` (резервная
копия аренд в двоичном формате Java Serialization),
`/export/full-report.xlsx|.docx`
(полный отчёт). Отдаёт `byte[]` с `Content-Disposition: attachment` и
соответствующим MIME-типом.
> 💬 **Сказать на защите:** экспорт отдаётся как вложение HTTP-ответа — браузер сам показывает «сохранить файл».

---

## 5. `dto/` — формы с валидацией (лаб. RegEx и валидация)

| DTO | Поля и ограничения |
|---|---|
| `RegistrationDto` | username `@Pattern` латиница 3–50; email `@Email`; пароль `@Size(4..72)`; подтверждение |
| `CarDto` | марка/модель `@NotBlank @Size(50)`; год `@Min(1980) @Max(2030)`; комплектация; госномер `@Pattern("\\d{4} [ABEIKMHOPCTX]{2}-[1-7]")` — бел. формат 5767 KM-4; цена `@Positive @Digits`; объём 0.5–8 л; привод/коробка/топливо `@NotNull` по enum |
| `RentalDto` | carId `@NotNull`; даты `@FutureOrPresent` |
| `EmailUpdateDto` | `@NotBlank @Email @Size(100)` |
| `PhoneUpdateDto` | `@Pattern("\\+375 \\(\\d{2}\\) \\d{3}-\\d{2}-\\d{2}")` — белорусский номер |
| `PasswordChangeDto` | старый/новый/подтверждение `@NotBlank`, `@Size(4..72)` |

Тексты ошибок — ключи локализации (`{car.plate.pattern}`), т.е. валидация
двуязычная. Контроллеры проверяют `@Valid` + `BindingResult`.
Отдельно `RentalSnapshot` — не форма, а снимок аренды для двоичной
сериализации: `implements Serializable`, `serialVersionUID`, статические
`toBytes` (`ObjectOutputStream`) и `fromBytes` (`ObjectInputStream`).
> 💬 **Сказать на защите:** валидация декларативная — аннотации на полях; RegEx применяется к госномеру и телефону; сообщения берутся из словарей RU/EN.

---

## 6. `exception/` — обработка ошибок

### `GlobalExceptionHandler.java`
`@ControllerAdvice` на все контроллеры: `NotFoundException` → страница 404;
`NoResourceFoundException` (несуществующий адрес) → 404 со статусом 404;
`BusinessRuleException` → страница «Действие невозможно» со статусом **409
Conflict**; прочее → 500 + запись в лог.
### `NotFoundException.java`, `BusinessRuleException.java`
Семантические исключения сервисов («не найдено», «нарушено правило»).
> 💬 **Сказать на защите:** пользователь никогда не видит stack trace — глобальный обработчик переводит исключения в понятные страницы с корректными кодами 404/409/500.

---

## 7. `model/` — сущности JPA

### `User.java`
Таблица `users` (user — зарезервировано): `username` unique, `password` —
BCrypt-хэш, `role` — `@Enumerated(STRING)`, `email` unique (нижний регистр),
`enabled` (Boolean; NULL = подтверждён), `phone`, `createdAt` —
`@CreationTimestamp`.
> 💬 **Сказать на защите:** перечисления хранятся строкой, пароль — только хэш BCrypt, регистрация — дата через `@CreationTimestamp`.

### `Car.java`
`brand`, `model`, `releaseYear`, `trimLevel`, `licensePlate` (unique),
`pricePerDay` (`BigDecimal`, scale 2), `status` (enum), `photoUrl`, `engineVolume`,
`driveType`, `transmission`, `fuelType`, `photos` — `@OneToMany(cascade=ALL,
orphanRemoval=true)` галерея.
> 💬 **Сказать на защите:** деньги — BigDecimal без ошибок округления; галерея — отдельная сущность, удаляется вместе с машиной каскадом.

### `CarPhoto.java`
Фото галереи: `car` (`@ManyToOne LAZY`), `url`, `position` (порядок в карусели).
### `Rental.java`
`client`, `car` (`@ManyToOne LAZY`), `startDate`/`endDate` (`LocalDate`),
`totalPrice`, `status`.
### `VerificationToken.java`
`token` (UUID, unique), `user`, `expiresAt` (24 ч), метод `isExpired()`.
### Перечисления
`Role` (CLIENT/MANAGER/ADMIN — имена = ролям Spring Security),
`CarStatus` (AVAILABLE/RENTED + cssClass бейджа),
`RentalStatus` (PENDING/ACTIVE/COMPLETED/CANCELLED),
`DriveType` (FRONT/REAR/ALL), `Transmission` (AUTOMATIC/MANUAL/CVT),
`FuelType` (PETROL/DIESEL/HYBRID/ELECTRIC).
> 💬 **Сказать на защите:** все перечисления хранятся в БД строкой (`EnumType.STRING`) — читаемо и безопасно к переименованию; переводы названий — в словарях, не в коде.

---

## 8. `repository/` — доступ к данным (Spring Data JPA)

Интерфейсы `JpaRepository`: CRUD генерируется по имени метода.

### `UserRepository.java`
`findByUsername`, `findByEmail`, `existsByUsername/Email`, `findPhonesByRole`
(`@Query` — телефоны менеджеров для контакта у клиента).
### `CarRepository.java`
Поиск `@Query` LIKE по марке/модели/номеру; `existsByLicensePlateIgnoreCaseAndIdNot`
(дубли номеров); `findByBrandAndModelIgnoreCase` (миграция демо-данных без
потери id).
### `RentalRepository.java`
**Пересечение интервалов**: `existsByCarIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(…AndIdNot)` —
существующая аренда перекрывает новую, если `start ≤ end2 и end ≥ start2`;
`findCarIdsBusyOn` (`@Query`) — машины, занятые сегодня; статистика кабинета
(`countByClientId`, `countByClientIdAndStatus`, `sum(totalPrice)`).
### `CarPhotoRepository.java`, `VerificationTokenRepository.java`
Галерея машины; поиск токена подтверждения.
> 💬 **Сказать на защите:** запросы описываются именами методов, а сложные условия (пересечение дат, суммирование) — JPQL-запросами; SQL не пишется вручную.

---

## 9. `service/` — бизнес-логика

### `UserService.java`
Реализует `UserDetailsService`: `loadUserByUsername` ищет по **username или
email**, собирает UserDetails c `disabled` по флагу. Регистрация (BCrypt,
`enabled=false` до подтверждения), смена email/пароля/телефона, смена роли и
удаление (защита от самоудаления), `getManagerPhone`.
> 💬 **Сказать на защите:** Spring Security сам аутентифицирует через этот сервис; пароли сверяются BCrypt-сравнением хэшей.

### `CarService.java`
CRUD, поиск, `normalizePlate`, `applyGallery` (перестройка фото из textarea),
`upsertDemoCar` (по марке+модели), `busyCarIdsToday`, защита удаления машины с
арендами.
### `RentalService.java`
Бронирование по датам: `create` (пересечение с ACTIVE, цена = дни × ставка,
PENDING), `confirm` (повторная проверка пересечения исключая заявку → ACTIVE,
машина не меняется), `complete`, `cancelByManager/cancelByClient` (только своя
и только PENDING).
> 💬 **Сказать на защите:** занятость — интервалы дат, а не флаг: условие `start1 ≤ end2 и end1 ≥ start2`; проверка дублируется при создании и при подтверждении.
### `MailService.java`
`JavaMailSender`; `isConfigured()` — если нет учётных данных, подтверждение
отключается штатно; письмо локализовано; ошибки SMTP откатывают транзакцию.
### `VerificationService.java`
UUID-токен 24 ч, ссылка `APP_BASE_URL/verify?token=…`, активация пользователя,
удаление токена.
### `ExportService.java`
Apache POI: `XSSFWorkbook` (Excel, 1–3 листа) и `XWPFDocument` (Word:
заголовок + таблицы). Три отчёта: свой, все аренды, полный (админ).
Плюс `rentalsBinary` — резервная копия аренд в файл `.ser` (Java Serialization).
> 💬 **Сказать на защите:** XLSX/DOCX — это ZIP с XML внутри; POI формирует их из данных предметной области — это управляемая сериализация.

---

## 10. `util/`

### `Messages.java`
Обёртка `MessageSource`: текст по ключу на языке текущего запроса
(`LocaleContextHolder`); нет ключа — возвращается сам ключ.
> 💬 **Сказать на защите:** единая точка получения локализованных строк и для шаблонов, и для исключений сервисов.

---

## 11. Ресурсы (`src/main/resources/`)

### `application.properties`
Подключение к PostgreSQL; `ddl-auto=update` (схема по сущностям);
`open-in-view=true` (ленивые связи в шаблонах); SMTP через переменные;
`app.base-url` для писем; `spring.messages.fallback-to-system-locale=false`
(иначе в Docker русский текст подменялся английским — системная локаль
контейнера en); `logging.file.name=logs/app.log` — файловый лог с ротацией
(в Docker папка `logs` проброшена на хост).
### `messages.properties` / `messages_en.properties` / `messages_ru.properties`
249 ключей: навигация, статусы, формы, ошибки валидации и бизнес-правил.
Базовый файл — русский.
### `static/css/style.css`
Поверх Bootstrap: hero-блок, размеры фото машин и слайдов карусели.
### `static/img/cars/*.svg` (16 файлов)
Нарисованные SVG-фото: машины, салон, экстерьер, заглушка. Лёгкие, без
лицензий, заменяются реальными фото через поле в форме менеджера.
> 💬 **Сказать на защите:** вся конфигурация внешняя (свойства + переменные окружения), тексты — в словарях; статика отдаётся Tomcat напрямую.

---

## 12. `templates/` — Thymeleaf (подробности синтаксиса — в DEFENSE.md, раздел 8)

| Файл | Что содержит |
|---|---|
| `fragments/header.html` | каркас: head, navbar (пункты по роли, переключатель RU/EN, контакт), footer, скрипты |
| `index.html` | главная: счётчики, карточки свободных машин с бейджем занятости |
| `cars.html` | каталог с поиском и колонками год/комплектация |
| `rental-form.html` | форма аренды + карусель фото + JS-предрасчёт суммы |
| `my-rentals.html` | аренды клиента, экспорт, контакт менеджера |
| `profile.html` | личный кабинет: профиль, статистика, 3 формы |
| `login.html`, `register.html` | вход и регистрация |
| `manager/car-form.html` | форма машины: 14 полей с валидацией |
| `manager/cars.html`, `manager/rentals.html` | таблицы управления, телефон клиента |
| `admin/users.html` | роли, удаление, полный отчёт |
| `error/403,404,500,business.html` | страницы ошибок обработчика |

Общие приёмы: `sec:authorize` (по роли), `th:text="#{ключ}"` (словарь),
`flash['ключ']` (уведомления), `th:field` + авт-CSRF в формах.
> 💬 **Сказать на защите:** 15 шаблонов собираются из общего фрагмента каркаса; каждый рендерит данные модели с учётом роли и локали.

---

## 13. Тесты (`src/test/`)

### `service/RentalServiceTest.java`
6 юнит-тестов на Mockito (без Spring и БД): расчёт стоимости (3 дня × 55 $ =
165 $), отказ при пересечении, отказ подтверждения при конкурирующей заявке,
успешное подтверждение непересекающихся дат, запрет отмены чужой заявки,
запрет завершения PENDING.
### `CourseworkApplicationTests.java`
Smoke-тест: контекст целиком поднимается на H2 (профиль `test`).
### `dto/RentalSnapshotTest.java`, `service/ExportServiceBinaryTest.java`
Двоичная сериализация: круговая проверка (запись через `ObjectOutputStream`
→ чтение через `ObjectInputStream` → данные совпали) и преобразование
сущностей в снимки. Без Spring и БД.
### `resources/application-test.properties`
Профиль test: H2 в памяти, `create-drop` — PostgreSQL для тестов не нужен.
Лог тестов пишется отдельно (`target/test.log`), не в `logs/app.log` приложения.
> 💬 **Сказать на защите:** бизнес-логика покрыта изолированными юнит-тестами (миллисекунды, без БД), плюс smoke-тест сборки всех бинов.

---

## 14. Статистика проекта

- Java-классов: **48** (1 вход, 6 конфигураций, 8 контроллеров, 7 DTO, 3
  исключения, 11 сущностей, 5 репозиториев, 6 сервисов, 1 утилита);
- шаблонов Thymeleaf: **15**; словарей локализации: **3** (249 ключей);
- тестов: **9** (8 юнит + 1 контекст);
- Docker: **2** файла (Dockerfile, compose) + `.env`; установщик Windows:
  `build-installer.ps1` (jpackage).
- GitHub Actions: **1** workflow (`.github/workflows/demo.yml`) — демо-сайт
  на сервере GitHub.

Развернуть описание любого файла подробнее — скажите, какой.
