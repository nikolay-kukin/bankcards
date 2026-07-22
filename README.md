# Система управления банковскими картами

Backend-приложение на Spring Boot, выполненное как тестовое задание. Исходная формулировка задания сохранена в [technical-specification.md](technical-specification.md): нужно реализовать API для управления банковскими картами, пользователями, ролями, просмотром карт и переводами между собственными картами пользователя.

Проект подготовлен как демонстрационный пример выполненного задания, а не как production-система.

## Реализованные требования

- Аутентификация и авторизация через Spring Security и JWT.
- Роли `ADMIN` и `USER` с разграничением доступа к API.
- Управление пользователями для администратора.
- Создание, просмотр, удаление и изменение статуса карт для администратора.
- Просмотр собственных карт пользователя с фильтрацией и пагинацией.
- Запрос блокировки своей карты пользователем.
- Переводы между собственными активными картами.
- Маскирование номера карты в API-ответах: `**** **** **** 1234`.
- Шифрование номера карты перед сохранением в БД.
- Liquibase-миграция схемы PostgreSQL.
- Swagger/OpenAPI-документация.
- Docker Compose для локального запуска.
- Unit/MockMvc-тесты для основной сервисной логики и части контроллеров.
- HTTP-сценарий ручной проверки в `bank-functional-test.http`.

## Стек

- Java 17
- Spring Boot 3
- Spring Security
- Spring Data JPA
- PostgreSQL
- Liquibase
- Gradle
- Docker / Docker Compose
- Swagger / OpenAPI
- JUnit 5, Mockito, MockMvc

## Структура проекта

```text
src/main/java/com/nikolaykukin/bankcards/
├── config/        # Security и demo init
├── controller/    # REST controllers
├── dto/           # Request/response DTO
├── entity/        # JPA entities
├── exception/     # Exceptions и handlers
├── repository/    # Spring Data repositories
├── security/      # JWT и security helpers
├── service/       # Use cases и implementation
└── util/          # Card number и crypto helpers

src/main/resources/
├── application.properties
└── db/migration/
```

## Быстрый запуск

Скопируйте демонстрационные настройки:

```bash
cp .env.example .env
```

Запустите приложение и PostgreSQL в Docker:

```bash
docker compose up --build
```

Приложение будет доступно на `http://localhost:8080`.

Для локального запуска приложения из IDE можно поднять только базу:

```bash
docker compose up -d db
./gradlew bootRun
```

## Demo credentials

При первом запуске приложение создаёт demo-администратора:

```text
username: admin
password: admin
```

Эти данные, JWT secret и AES key из `.env.example` предназначены только для локального запуска и демонстрации. Для любого реального окружения их нужно заменить через переменные окружения.

## Swagger и OpenAPI

После запуска доступны:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- OpenAPI YAML: `http://localhost:8080/v3/api-docs/yaml`

Статические версии спецификации лежат в `docs/openapi.json` и `docs/openapi.yaml`.

## Проверка

Unit/MockMvc-тесты:

```bash
./gradlew test
```

Ручной end-to-end сценарий для HTTP Client в IntelliJ IDEA:

```text
bank-functional-test.http
```

Сценарий проверяет вход администратора, создание пользователя, создание двух карт, вход пользователя, запрос блокировки, перевод между картами и просмотр балансов.

## Ограничения

- Проект является тестовым заданием и не претендует на production-ready banking backend.
- Demo-пароли и ключи нужны только для локального запуска.
- Регистрация пользователей вынесена в admin API, публичная регистрация не реализована.
- Интеграционный `.http` сценарий рассчитан на чистую локальную БД; при повторном запуске возможны ожидаемые ошибки из-за уже созданных пользователей и карт.
- Тесты покрывают основную сервисную логику и часть HTTP-слоя, но не являются полным end-to-end покрытием.

## Документация

- [technical-specification.md](technical-specification.md) - исходное тестовое задание.
- `docs/openapi.yaml` - OpenAPI-спецификация.
- `docs/javadoc/` - сгенерированная JavaDoc-документация.
