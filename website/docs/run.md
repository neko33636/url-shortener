---
sidebar_position: 2
---

# Запуск

## Требования

- Java 17+
- Docker Desktop

## Инфраструктура

```bash
docker compose up -d
```

| Сервис   | Порт |
|----------|------|
| Postgres | 5438 |
| Redis    | 6379 |
| Kafka    | 9092 |

## Приложение

```bash
./mvnw spring-boot:run
```

Windows:

```bat
.\mvnw.cmd spring-boot:run
```

Приложение доступно на [http://localhost:8080](http://localhost:8080).

Администратор по умолчанию: `admin` / `admin`.
