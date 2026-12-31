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
- Секреты: `TELEGRAM_BOT_TOKEN`, `TELEGRAM_CHAT_ID`. `GITHUB_TOKEN` GitHub выдаёт автоматически на каждый запуск.
- Предопределённые значения: `github.sha`, `github.ref`, `github.ref_name`, `github.run_id`.

### 2. Деплой

Заглушка `deploy-stub` скачивает JAR и печатает контур, версию и коммит.  
Матрица: `dev`, `test`, `prod`.  
Запуск только с ветки `master`, если `ENABLE_DEPLOY` не равна `false`.

### 3. Нотификации и статус

После сборки job `notify` пишет summary и отправляет Markdown-сообщение в Telegram: версия, коммит, статус сборки и деплоя.

### 4. Шаблоны

- Composite action: `.github/actions/setup-java-maven/action.yml` (аналог шаблона / `extends`).
- Reusable workflow: `.github/workflows/reusable-maven.yml` (аналог `include`).
- Matrix для выбора контура деплоя.

### 5. Качество кода

- Линтер: Maven Checkstyle, конфиг `checkstyle.xml`. В workflow `CI` job `lint` запускает `checkstyle:check`.
- Workflow `CI` на `master` и pull request запускает все Maven-тесты: `ShortCodeGeneratorTest`, `UrlValidatorTest` и `UrlShortenerApplicationTests`.
- Отдельный workflow `Unit tests` запускает `ShortCodeGeneratorTest` и `UrlValidatorTest` на push во все ветки, кроме `master`, если изменились `src/`, `pom.xml`, `checkstyle.xml` или связанные файлы CI.
- На pull request job `code-quality` публикует отчёт Checkstyle через `dbelyaev/action-checkstyle`.

### 6. Безопасность

- SAST: CodeQL для Java.
- Secret detection: Gitleaks.

### 7. Правила запуска

- Деплой только с `master`.
- Workflow `Unit tests` не запускается на `master`. Полный прогон тестов при этом остаётся в `CI`.
- `CI`, `Unit tests` и Pages стартуют при изменении нужных путей. `CI` также можно запустить вручную через `workflow_dispatch`.
- Деплой можно отключить переменной `ENABLE_DEPLOY=false`.
- Scheduled pipeline: каждый понедельник в 06:00 UTC, тесты и Gitleaks.

### 8. Релизы и документация

- Workflow `Release` срабатывает на тег `v*`.
- Release Notes генерируются по коммитам и публикуются в GitHub Releases вместе с JAR.
- Документация собрана на Docusaurus в каталоге `website/` и публикуется на GitHub Pages.

## Как проверить

1. Actions: https://github.com/neko33636/url-shortener/actions
2. CI на `master`: https://github.com/neko33636/url-shortener/actions/runs/52248946693
3. Unit tests на ветке `ci-demo`: https://github.com/neko33636/url-shortener/actions/runs/52245277679
4. Code Quality на pull request: https://github.com/neko33636/url-shortener/pull/1
5. Релиз `v1.0.0`: https://github.com/neko33636/url-shortener/releases/tag/v1.0.0
6. Документация: https://neko33636.github.io/url-shortener/
7. Уведомления приходят в Telegram после завершения `CI`.
