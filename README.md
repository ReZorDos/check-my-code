# CheckMyCode

Учебная платформа взаимного peer-review кода. Студенты загружают решения заданий, проверяют работы друг друга по заданным критериям, оставляют построчные комментарии, а платформа автоматически агрегирует оценки. Преподаватель может отслеживать активность и качество проверок.

---

## Содержание

- [Стек технологий](#стек-технологий)
- [Архитектура](#архитектура)
- [Быстрый старт](#быстрый-старт)
- [Переменные окружения](#переменные-окружения)
- [Разработка](#разработка)
- [CI/CD](#cicd)

---

## Стек технологий

| Слой | Технологии |
|---|---|
| Язык / Рантайм | Java 17 |
| Фреймворк | Spring Boot 3.5, Spring Cloud 2025.0 |
| API-шлюз | Spring Cloud Gateway (WebFlux) |
| Service Discovery | Netflix Eureka |
| Очередь сообщений | Apache Kafka (KRaft, без Zookeeper) |
| Аутентификация | Keycloak 25 — OAuth2 / OpenID Connect, JWT |
| Сессии / Кэш | Redis 7 |
| Реляционные БД | PostgreSQL 15 (три отдельных инстанса) |
| Документ-ориентированная БД | MongoDB 7 |
| Объектное хранилище | MinIO (S3-совместимое) |
| Миграции схемы | Liquibase |
| Маппинг | MapStruct |
| Сборка | Gradle 8.12 (multi-project build) |
| Контейнеризация | Docker, Docker Compose |
| CI/CD | GitLab CI |

---

## Архитектура

Приложение построено как набор микросервисов с событийно-ориентированным взаимодействием через Kafka. Все внешние запросы проходят через API Gateway, который выполняет аутентификацию через Keycloak и маршрутизирует трафик к нужному сервису через Eureka.

```
Браузер
   |
   v
API Gateway (:8086)  <-->  Keycloak (:8180)
   |                        Redis (:6379)
   | Eureka Discovery
   |
   +-- Task Service (:8081)         PostgreSQL (:5433)
   +-- Submission Service (:8082)   PostgreSQL (:5437) + MinIO (:9000)
   +-- Review Service (:8083)       PostgreSQL (:5434)
   +-- Notification Service (:8084) MongoDB (:27017)

Kafka (:9094)  -- связывает все сервисы асинхронно
Eureka Server (:8761) -- реестр сервисов
```

### Сервисы

| Сервис | Порт | Назначение |
|---|---|---|
| `eureka-server` | 8761 | Реестр сервисов |
| `api-gateway` | 8086 | Маршрутизация, OAuth2-логин, агрегация Swagger |
| `task-service` | 8081 | Управление заданиями, события истечения срока |
| `submission-service` | 8082 | Загрузка и хранение решений (MinIO) |
| `review-service` | 8083 | Назначение проверяющих, критерии, оценки |
| `notification-service` | 8084 | Email-уведомления по Kafka-событиям |

Общий код вынесен в модули `common-library`, `common-starter`, `security-starter`.

---

## Быстрый старт

### Требования

- Docker и Docker Compose
- JDK 17 (только для локальной сборки без Docker)

### 1. Клонировать репозиторий

```bash
git clone <repo-url>
cd checkmycode
```

### 2. Настроить окружение

```bash
cp .env.example .env
```

Открыть `.env` и заполнить все значения с `changeme` — как минимум пароли к БД, MinIO, Keycloak и почтовый аккаунт. Подробнее — в разделе [Переменные окружения](#переменные-окружения).

### 3. Запустить все сервисы

```bash
docker compose -f docker-compose.yaml up -d
```

Docker Compose поднимет инфраструктуру (PostgreSQL x3, MongoDB, Redis, MinIO, Kafka, Keycloak) и все микросервисы. Keycloak при первом запуске импортирует готовый realm из `keycloak/realm-export.json`.

### 4. Проверить доступность

| Адрес | Что там |
|---|---|
| `http://localhost:8086` | API Gateway (точка входа) |
| `http://localhost:8086/swagger-ui.html` | Swagger UI (все сервисы) |
| `http://localhost:8761` | Eureka Dashboard |
| `http://localhost:8180/admin` | Keycloak Admin Console |
| `http://localhost:9001` | MinIO Console |

### 5. Остановить

```bash
docker compose -f docker-compose.yaml down
```

Добавьте `-v` чтобы также удалить тома с данными.

---

## Переменные окружения

Все переменные описаны в `.env.example`. Ключевые группы:

**Kafka**
```
SPRING_KAFKA_BOOTSTRAP_SERVERS=localhost:9094
KAFKA_KRAFT_CLUSTER_ID=<uuid>   # генерируется: kafka-storage.sh random-uuid
```

**Базы данных (PostgreSQL)**
```
TASK_DATASOURCE_URL / USERNAME / PASSWORD
SUBMISSION_DATASOURCE_URL / USERNAME / PASSWORD
REVIEW_DATASOURCE_URL / USERNAME / PASSWORD
```

**MinIO**
```
MINIO_ENDPOINT=http://localhost:9000
MINIO_ACCESS_KEY=...
MINIO_SECRET_KEY=...
MINIO_BUCKET_NAME=code-solution-bucket
```

**Keycloak**
```
KEYCLOAK_ADMIN_USER / KEYCLOAK_ADMIN_PASSWORD
KEYCLOAK_DB_USERNAME / KEYCLOAK_DB_PASSWORD
KEYCLOAK_CLIENT_SECRET          # секрет клиента api-gateway-client
KEYCLOAK_ADMIN_SECRET           # секрет клиента notification-service-client
```

**Email (Gmail SMTP)**
```
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=...
MAIL_PASSWORD=...   # App Password, не пароль аккаунта
```

**Redis**
```
REDIS_HOST=localhost
REDIS_PORT=6379
```

**Деплой**
```
SERVER_HOST=localhost   # публичный IP или домен без http://
```

---

## Разработка

### Сборка

```bash
# Все модули
./gradlew build

# Конкретный сервис
./gradlew :task-service:build
```

### Тесты

```bash
./gradlew :task-service:test :review-service:test :submission-service:test
```

### Запуск отдельного сервиса локально

Убедитесь, что инфраструктура (БД, Kafka, Keycloak, Redis) поднята через Docker Compose, затем:

```bash
./gradlew :task-service:bootRun
```

### Структура проекта

```
checkmycode/
├── api-gateway/
├── eureka-server/
├── task-service/
├── submission-service/
├── review-service/
├── notification-service/
├── common-library/       # общие DTO и модели
├── common-starter/       # общая автоконфигурация Spring Boot
├── security-starter/     # общая конфигурация OAuth2
├── keycloak/             # realm-export.json
├── docker-compose.yaml   # среда разработки
├── docker-compose.prod.yml
├── .env.example
└── build.gradle
```

---

## CI/CD

Пайплайн GitLab CI состоит из трёх стадий (`.gitlab-ci.yml`):

| Стадия | Триггер | Что делает |
|---|---|---|
| `test` | Любой push в любую ветку (включая merge в `main`) | Запускает JUnit-тесты трёх сервисов в контейнере `gradle:8.12-jdk17` |
| `docker` | Только `main` | Собирает Docker-образы всех 6 сервисов, пушит в GitLab Container Registry (тег `latest` + SHA коммита) |
| `deploy` | Только `main` | Копирует compose-файлы на сервер по SSH, выполняет `docker compose pull` и `docker compose up -d` |

### Необходимые CI/CD переменные (GitLab Settings → CI/CD → Variables)

| Переменная | Описание |
|---|---|
| `SSH_PRIVATE_KEY` | Приватный SSH-ключ для доступа к серверу |
| `SSH_KNOWN_HOSTS` | Публичный ключ сервера (`ssh-keyscan <host>`) |
| `DEPLOY_USER` | Пользователь на сервере |
| `DEPLOY_HOST` | IP или домен сервера |
| `DEPLOY_PATH` | Путь на сервере, куда деплоить |

Переменные `CI_REGISTRY_*` предоставляются GitLab автоматически.
