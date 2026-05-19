# CRM-system

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-green)

Тестовое задание для SHIFT Lab - REST API для учета продавцов и их транзакций с базовой аналитикой по выручке.

## Авторы 

Софья Сидоренко 

GitHub: https://github.com/alassskaa

## Стек технологий

- Java 17, Gradle
- Spring Boot 3.3.5 (Web, Data JPA, Validation)
- PostgreSQL (prod) + H2 (test)
- Hibernate 6.5, MapStruct, Lombok
- springdoc-openapi (Swagger UI)
- JUnit 5, Mockito, AssertJ, JaCoCo

## Технические требования 

- **Java 17** (JDK)
- **Docker Desktop**

PostgreSQL запускается при помощи Docker. Gradle ставить не нужно, используется Gradle Wrapper.

## Запуск 

Для запуска необходимо: 

### 1. Склонировать репозиторий

```bash
git clone https://github.com/alassskaa/CRM-system.git
```

### 2. Перейти в корневую папку проекта

```bash 
cd CRM-system
```

### 3. Запустить PostgreSQL при помощи Docker

Предварительно необходимо запустить Docker Desktop.

```bash
docker compose up -d
```

Контейнер `crm-postgres` поднимется на порту 5432. Для проверки необходимо выполнить команду:

```bash
docker compose ps
```

В колонке `STATUS` должно быть `Up (healthy)`.

### 4. Запустить приложение

```bash
./gradlew bootRun
```

### 5. Открыть Swagger UI

В браузере в адресной строке прописать: 

`http://localhost:8080/swagger-ui.html`

Все REST-эндпоинты доступны для тестирования прямо из браузера.

### 6. Остановка 

Остановить работу приложения: 

`Ctrl + C` в терминале 

Остановить контейнер (данные сохранятся): 

```bash 
docker compose stop
```

Очистить и удалить контейнер: 

```bash
docker compose down -v
```

## Структура проекта

```
CRM-system/
├── docker-compose.yml                    ← Postgres в Docker
├── build.gradle                          ← зависимости и плагины
├── README.md
└── src/
    ├── main/
    │   ├── java/ru/sidorenko/crmsystem/
    │   │   ├── CrmSystemApplication.java     ← точка входа Spring Boot
    │   │   ├── controller/                   ← эндпоинты
    │   │   ├── service/                      ← бизнес-логика
    │   │   ├── repository/                   ← Spring Data JPA
    │   │   ├── entity/                       ← сущности
    │   │   ├── dto/                          ← объекты для API
    │   │   │   ├── seller/
    │   │   │   └── transaction/
    │   │   ├── mapper/                       ← MapStruct-конвертеры
    │   │   └── exceptions/                   ← кастомные исключения
    │   └── resources/
    │       ├── application.properties        ← конфигурация
    │       └── schema.sql                    ← DDL для PostgreSQL
    └── test/
        ├── java/ru/sidorenko/crmsystem/
        │   ├── service/                          ← юнит-тесты (Mockito)
        │   └── controller/                       ← интеграционные тесты (MockMvc + H2)
        └── resources/
            └── application-test.properties           ← конфигурация для тестов (H2)
```

## Сущности

### Seller (Продавец)

Сущность, представляющая продавца 

| Поле               | Тип             | Описание                                              |
|--------------------|-----------------|-------------------------------------------------------|
| `id`               | `Long`          | Уникальный идентификатор (автоинкремент)              |
| `name`             | `String`        | Имя продавца                                          |
| `contactInfo`      | `String`        | Контактная информация продавца                        |
| `registrationDate` | `LocalDateTime` | Дата и время регистрации продавца в системе           |
| `isActive`         | `Boolean`       | **Техническое поле**. Флаг активности для soft-delete |

### Transaction (Транзакция)

Финансовая операция, совершённая продавцом.

| Поле              | Тип             | Описание                                                                                  |
|-------------------|-----------------|-------------------------------------------------------------------------------------------|
| `id`              | `Long`          | Уникальный идентификатор (автоинкремент)                                                  |
| `seller`          | `Seller`        | Ссылка на продавца, к которому относится транзакция (внешний ключ на сущность "Продавец") |
| `amount`          | `BigDecimal`    | Сумма транзакции (десятичное число)                                                       |
| `paymentType`     | `PaymentType`   | Тип оплаты (`CASH`, `CARD`, `TRANSFER`)                                                   |
| `transactionDate` | `LocalDateTime` | дата и время совершения транзакции                                                        |

### PaymentType (enum)

- **`CASH`** — наличные
- **`CARD`** — карта
- **`TRANSFER`** — банковский перевод


## API-эндпоинты

Полная интерактивная документация — Swagger UI: http://localhost:8080/swagger-ui.html

### Продавцы (`/api/sellers`)

| Метод    | Путь                             | Описание                         | Возможные статусы   |
|----------|----------------------------------|----------------------------------|---------------------|
| `GET`    | `/api/sellers`                   | Список всех продавцов            | `200`               |
| `GET`    | `/api/sellers/{id}`              | Инфо о конкретном продавце       | `200`, `404`        |
| `POST`   | `/api/sellers`                   | Создать нового продавца          | `201`, `400`        |
| `PUT`    | `/api/sellers/{id}`              | Обновить инфо о продавце         | `200`, `400`, `404` |
| `DELETE` | `/api/sellers/{id}`              | Удалить продавца                 | `204`, `404`        |
| `GET`    | `/api/sellers/{id}/transactions` | Получить все транзакции продавца | `200`, `404`        |

**Пример запроса на создание:**

```http
POST /api/sellers
Content-Type: application/json

{
    "name": "Иван",
    "contactInfo": "ivan@example.com"
}
```

**Пример ответа (`201 Created`):**

```json
{
    "id": 1,
    "name": "Иван",
    "contactInfo": "ivan@example.com",
    "registrationDate": "2026-05-18T22:30:00"
}
```

### Транзакции (`/api/transactions`)

| Метод  | Путь                     | Описание                                    | Возможные статусы   |
|--------|--------------------------|---------------------------------------------|---------------------|
| `GET`  | `/api/transactions`      | Получить список всех транзакций             | `200`               |
| `GET`  | `/api/transactions/{id}` | Получить информацию о конкретной транзакции | `200`, `404`        |
| `POST` | `/api/transactions`      | Создать новую транзакцию                    | `201`, `400`, `404` |

**Пример запроса на создание:**

```http
POST /api/transactions
{
    "sellerId": 1,
    "amount": 1500.00,
    "paymentType": "CARD"
}
```

**Пример ответа (`201 Created`):**

```json
{
    "id": 1,
    "seller": {
        "id": 1,
        "name": "Иван"
    },
    "amount": 1500.00,
    "paymentType": "CARD",
    "transactionDate": "2026-05-18T22:35:00"
}
```

### Аналитика (`/api/analytics`)

| Метод | Путь                                     | Query-параметры           | Возможные статусы |
|-------|------------------------------------------|---------------------------|-------------------|
| `GET` | `/api/analytics/most-productive-seller`  | `from`, `to`              | `200`, `400`      |
| `GET` | `/api/analytics/sellers-below-threshold` | `from`, `to`, `threshold` | `200`, `400`      |

- `from`, `to` — даты в формате ISO-8601, например `2026-01-01T00:00:00`.
- `threshold` — десятичное число.

**Особенности:**

- При отсутствии данных за период `most-productive-seller` возвращает `200` с телом `null`.
- При отсутствии подходящих продавцов `sellers-below-threshold` возвращает `200` с пустым массивом `[]`.
- При `from > to` оба эндпоинта возвращают `400`.

### Формат ошибок

Все ошибки возвращаются единообразно:

```json
{
    "status": 404,
    "message": "Продавец с id 5 не найден",
    "timestamp": "2026-05-18T22:30:00"
}
```

| Статус                      | Когда возникает                                                                          |
|-----------------------------|------------------------------------------------------------------------------------------|
| `400 Bad Request`           | Невалидное тело запроса, нарушены ограничения Bean Validation, некорректный диапазон дат |
| `404 Not Found`             | Ресурс не найден (продавец, транзакция)                                                  |
| `500 Internal Server Error` | Необработанная серверная ошибка                                                          |


## Архитектурные решения

### Soft delete продавцов

В сущности `Seller` добавлено техническое поле `isActive`. При удалении продавца выполняется не `DELETE`, а `UPDATE is_active = false`.

Это сделано для сохранения историчности данных: физическое удаление продавца повлекло бы за собой потерю связи с его транзакциями.

Поле `isActive` техническое, не возвращается в DTO (`SellerResponseDto`).

### Тип оплаты — enum

В реализации использован Java-enum `PaymentType` (`CASH`, `CARD`, `TRANSFER`) с сериализацией через `@Enumerated(EnumType.STRING)`. Это предотвращает опечатки.

### Partial update продавца

`PUT /api/sellers/{id}` поддерживает частичное обновление: клиент может прислать только те поля, которые хочет изменить.

Реализовано через MapStruct с `nullValuePropertyMappingStrategy = IGNORE`: поля DTO со значением `null` не перезаписывают существующие данные в сущности.


## Тестирование

В проекте тесты на двух уровнях: юнит-тесты сервисов и интеграционные тесты API.

### Структура

```
src/test/java/ru/sidorenko/crmsystem/
├── service/                                 ← юнит-тесты (JUnit 5 + Mockito)
│   ├── SellerServiceTest.java                
│   ├── TransactionServiceTest.java 
│   └── AnalyticsServiceTest.java
└── controller/                               ← интеграционные тесты (MockMvc + H2)
    ├── AbstractIntegrationTest.java          ← базовый класс
    ├── SellerControllerIntegrationTest.java 
    ├── TransactionControllerIntegrationTest.java 
    └── AnalyticsControllerIntegrationTest.java
```

### Подход

**Юнит-тесты** проверяют бизнес-логику сервисов в изоляции: репозитории и мапперы мокаются через Mockito, Spring-контекст не поднимается.

**Интеграционные тесты** проверяют API-контракт end-to-end: поднимается Spring-контекст, запросы идут через `MockMvc`, данные читаются и пишутся в H2 in-memory в режиме совместимости с PostgreSQL.

Тесты покрывают:
- успешные сценарии;
- обработку «не найдено» (404);
- валидацию входных данных (400);
- soft delete и его влияние на последующие запросы;
- аналитические запросы с разными периодами и пороговыми значениями;
- граничные случаи (пустой период, некорректный диапазон дат).

### Запуск

```bash
./gradlew clean test
```

Тесты используют отдельную конфигурацию `src/test/resources/application-test.properties`с H2 in-memory. **Запуск тестов не требует Docker или работающего PostgreSQL.**

### Отчёт о покрытии

Генерируется автоматически. Открыть отчёт:

```bash
open build/reports/jacoco/test/html/index.html
```
