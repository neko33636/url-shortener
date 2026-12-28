---
sidebar_position: 3
---

# API

| Метод | Путь | Auth | Описание |
|-------|------|------|----------|
| POST | `/api/auth/register` | нет | Регистрация |
| POST | `/api/auth/login` | нет | Вход |
| POST | `/api/urls` | USER/ADMIN | Создать короткую ссылку |
| GET | `/api/urls` | USER/ADMIN | Список ссылок |
| GET | `/api/urls/{code}/stats` | owner/ADMIN | Статистика кликов |
| GET | `/r/{code}` | нет | Редирект и событие клика |

## Тесты

```bash
./mvnw test
```

Тесты используют H2 и in-memory заглушки вместо Redis и Kafka.
