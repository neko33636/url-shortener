# Отчёт по практическому заданию CI/CD

Проект: EasyLink (`url-shortener`)  
Платформа: GitHub Actions  
Репозиторий: https://github.com/neko33636/url-shortener

Реальный деплой на виртуальную машину не делался. Для контуров `dev` / `test` / `prod` используется джоба-заглушка.

## Что сделано

### 1. Пайплайн сборки

- Сборка: `./mvnw -DskipTests package` в workflow `CI`.
- Артефакты: JAR приложения, отчёты тестов и JaCoCo.
- Структура: отдельные jobs, связи через `needs`, шаги внутри jobs.
- Переменные: `JAVA_VERSION`, `APP_NAME`, `APP_VERSION`.
- Секреты: `GITHUB_TOKEN`, `TELEGRAM_BOT_TOKEN`, `TELEGRAM_CHAT_ID`.
- Предопределённые значения: `github.sha`, `github.ref`, `github.ref_name`, `github.run_id`.

### 2. Деплой

Заглушка `deploy-stub` скачивает JAR и печатает контур, версию и коммит.  
Матрица: `dev`, `test`, `prod`.  
Запуск только с ветки `master`, если `ENABLE_DEPLOY` не равна `false`.

### 3. Нотификации и статус

После сборки job `notify` пишет summary и при наличии секретов отправляет Markdown-сообщение в Telegram: версия, коммит, статус сборки и деплоя.

Пока секреты не заданы, шаг пропускается и пайплайн не падает.

### 4. Шаблоны

- Composite action: `.github/actions/setup-java-maven/action.yml` (аналог шаблона / `extends`).
- Reusable workflow: `.github/workflows/reusable-maven.yml` (аналог `include`).
- Matrix для выбора контура деплоя.

### 5. Качество кода

- Линтер: Maven Checkstyle, конфиг `checkstyle.xml`.
- Unit-тесты `ShortCodeGeneratorTest` и `UrlValidatorTest` запускаются workflow `Unit tests` на всех ветках, кроме `master`.
- На pull request Checkstyle публикуется через reviewdog.

### 6. Безопасность

- SAST: CodeQL для Java.
- Secret detection: Gitleaks.

### 7. Правила запуска

- Деплой только с `master`.
- Unit-тесты не запускаются на `master`.
- CI и Pages стартуют только при изменении нужных путей.
- Деплой можно отключить переменной `ENABLE_DEPLOY=false`.
- Ручной запуск CI через `workflow_dispatch`.
- Scheduled pipeline: каждый понедельник в 06:00 UTC.

### 8. Релизы и документация

- Workflow `Release` срабатывает на тег `v*`.
- Release Notes генерируются по коммитам и публикуются в GitHub Releases вместе с JAR.
- Документация собрана на Docusaurus в каталоге `website/` и публикуется на GitHub Pages.

## Как проверить

1. Открыть вкладку Actions: https://github.com/neko33636/url-shortener/actions
2. Для unit-тестов открыть любую ветку, кроме `master`.
3. Для Code Quality открыть pull request.
4. Для релиза создать тег `v1.0.0`.
5. Для уведомлений добавить секреты `TELEGRAM_BOT_TOKEN` и `TELEGRAM_CHAT_ID`.
6. Для Pages включить Settings → Pages → Source: GitHub Actions.

## Что нужно сделать вручную после клонирования

1. Создать Telegram-бота и добавить секреты в Settings → Secrets and variables → Actions.
2. Включить GitHub Pages с источником GitHub Actions.
3. При необходимости задать переменную `ENABLE_DEPLOY`.
