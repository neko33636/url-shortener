---
slug: /
sidebar_position: 1
---

# EasyLink

EasyLink — учебный сервис сокращения ссылок на Spring Boot.

## Возможности

- создание коротких ссылок длиной 7 символов;
- HTTP 302 редирект на исходный URL;
- REST API и веб-интерфейс;
- роли `USER` и `ADMIN`;
- кэш редиректов в Redis;
- асинхронный учёт кликов через Kafka;
- статистика переходов.

## Архитектура

```
Redirect  →  Redis (hit?)  →  PostgreSQL (miss)
          →  Kafka (link-clicked)  →  Consumer  →  click_stats
```
