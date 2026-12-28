# EasyLink — URL Shortener

[![CI](https://github.com/neko33636/url-shortener/actions/workflows/ci.yml/badge.svg)](https://github.com/neko33636/url-shortener/actions/workflows/ci.yml)

Сервис сокращения ссылок на Spring Boot: REST API, PostgreSQL, Redis-кэш редиректов,
асинхронный сбор кликов через Kafka и базовая аналитика.

Документация: https://neko33636.github.io/url-shortener/

## Возможности

- Генерация коротких ссылок фиксированной длины (7 символов)
- Уникальные short codes
- HTTP 302 редирект на исходный URL
- REST API для создания ссылок и просмотра списка
- Статистика переходов: `GET /api/urls/{shortCode}/stats`
- Авторизация пользователей (Spring Security, session)
- Роли: USER (свои ссылки), ADMIN (все ссылки)
- Кэширование редиректов в Redis (cache-aside, TTL)
- События кликов в Kafka → агрегация в PostgreSQL
- Web-интерфейс (Thymeleaf + Bootstrap)
- Docker Compose: PostgreSQL, Redis, Kafka

## Технологии

- Java 17+, Spring Boot
- Spring Web, Spring Data JPA, Spring Security
- PostgreSQL, Redis, Apache Kafka
- Hibernate, Maven, Thymeleaf, Docker

## Архитектура

```
Redirect  →  Redis (hit?)  →  PostgreSQL (miss)
          →  Kafka (link-clicked)  →  Consumer  →  click_stats
```

Слои приложения: controller → service → repository → database / cache / broker

## Требования

- **Java 17+** (`java -version`). Если в PATH старая JDK, задайте `JAVA_HOME` на JDK 17 или новее.
- **Docker Desktop** (для PostgreSQL, Redis и Kafka).
- Maven Wrapper уже лежит в репозитории (`mvnw` / `mvnw.cmd`), отдельно Maven ставить не нужно.

## Запуск

### 1. Инфраструктура

Из корня репозитория:

```bash
docker compose up -d
```

Дождитесь, пока контейнеры станут `healthy`:

```bash
docker compose ps
```

| Сервис   | Порт | Контейнер                |
|----------|------|--------------------------|
| Postgres | 5438 | `url-shortener-postgres` |
| Redis    | 6379 | `url-shortener-redis`    |
| Kafka    | 9092 | `url-shortener-kafka`    |

### 2. Приложение

Linux / macOS:

```bash
./mvnw spring-boot:run
```

Windows (PowerShell или cmd):

```bat
.\mvnw.cmd spring-boot:run
```

Приложение: http://localhost:8080

Admin по умолчанию: `admin` / `admin` (см. `application.properties`).

### 3. Остановка

В терминале с приложением нажмите `Ctrl+C`, затем остановите контейнеры:

```bash
docker compose down
```

Данные Postgres сохраняются в Docker-томе `postgres_data`. Чтобы удалить и их: `docker compose down -v`.

## Основные API

| Метод | Путь | Auth | Описание |
|-------|------|------|----------|
| POST | `/api/auth/register` | нет | Регистрация |
| POST | `/api/auth/login` | нет | Вход |
| POST | `/api/urls` | USER/ADMIN | Создать короткую ссылку |
| GET | `/api/urls` | USER/ADMIN | Список ссылок |
| GET | `/api/urls/{code}/stats` | owner/ADMIN | Статистика кликов |
| GET | `/r/{code}` | нет | Редирект + событие клика |

## Тесты

Тесты используют H2 и in-memory заглушки вместо Redis/Kafka:

```bash
./mvnw test
```

Windows: `.\mvnw.cmd test`

Проверка стиля кода:

```bash
./mvnw checkstyle:check
```

## CI/CD

Пайплайн на GitHub Actions: сборка, артефакты, unit-тесты, Checkstyle, CodeQL, Gitleaks,
заглушка деплоя на `dev`/`test`/`prod` и уведомления в Telegram.

Секреты для уведомлений: `TELEGRAM_BOT_TOKEN`, `TELEGRAM_CHAT_ID`.
Переменная `ENABLE_DEPLOY=false` отключает заглушку деплоя.

Краткий отчёт: [CI_CD_REPORT.md](CI_CD_REPORT.md).

## Автор

Maksim Borodin
