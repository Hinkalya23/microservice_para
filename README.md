# E-Commerce Microservices Platform (Учебный проект)

Микросервисная платформа интернет-магазина на `Java 17 + Spring Boot + Spring Cloud`.

## Состав системы

1. `service-registry` (Eureka)
2. `config-server` (Spring Cloud Config, native repo)
3. `api-gateway` (Spring Cloud Gateway + JWT защита)
4. `user-service` (CRUD пользователей + выдача JWT)
5. `product-service` (CRUD товаров + фильтр цены + изменение остатков + Redis cache)
6. `order-service` (создание заказов + статусы + вызов product-service + Circuit Breaker)
7. `notification-service` (логирование уведомлений о заказах)

## Архитектурная схема

```mermaid
flowchart LR
  C[Client] --> G[API Gateway]
  G --> U[user-service]
  G --> P[product-service]
  G --> O[order-service]
  G --> N[notification-service]

  U --> PG[(PostgreSQL user_db)]
  P --> PG2[(PostgreSQL product_db)]
  O --> PG3[(PostgreSQL order_db)]
  N --> PG4[(PostgreSQL notification_db)]

  P --> R[(Redis)]
  O --> P
  O --> N

  U -.register.-> E[Eureka]
  P -.register.-> E
  O -.register.-> E
  N -.register.-> E
  G -.register.-> E
  Cfg[Config Server] -.-> U
  Cfg -.-> P
  Cfg -.-> O
  Cfg -.-> N
  Cfg -.-> G
```

## Реализованные требования

- Отдельное Spring Boot приложение на каждый сервис
- Database-per-service (отдельные БД: `user_db`, `product_db`, `order_db`, `notification_db`)
- DTO отделены от Entity
- Глобальные обработчики ошибок (`@RestControllerAdvice`)
- Логирование через `SLF4J`
- Swagger/OpenAPI для сервисов
- Actuator + Prometheus metrics
- JWT авторизация и защита на API Gateway
- Circuit Breaker + fallback в `order-service`
- Кэширование списка товаров (`GET /api/products`) через Redis
- Docker Compose + Kubernetes манифесты + GitHub Actions pipeline

## Быстрый запуск через Docker Compose

```bash
mvn -B package -DskipTests
docker-compose up --build -d
```

Примечание: в некоторых окружениях доступна команда `docker compose` вместо `docker-compose`.

Порты:

- Gateway: `8080`
- Eureka: `8761`
- Config Server: `8888`
- User: `8081`
- Product: `8082`
- Order: `8083`
- Notification: `8084`
- Prometheus: `9090`

Smoke-test после запуска:

```bash
./docker/smoke-test.sh
```

## Запуск в Kubernetes

```bash
kubectl apply -f k8s/manifests.yaml
```

Проверки для защиты:

```bash
kubectl get pods -n ecommerce
kubectl scale deploy/product-service -n ecommerce --replicas=3
kubectl rollout restart deploy/product-service -n ecommerce
kubectl rollout status deploy/product-service -n ecommerce
```

## Swagger UI

- User: `http://localhost:8081/swagger-ui.html`
- Product: `http://localhost:8082/swagger-ui.html`
- Order: `http://localhost:8083/swagger-ui.html`
- Notification: `http://localhost:8084/swagger-ui.html`
- Gateway: `http://localhost:8080/swagger-ui.html`

## Основные API

### User Service

- `POST /api/users`
- `GET /api/users/{id}`
- `GET /api/users`
- `PUT /api/users/{id}`
- `DELETE /api/users/{id}`
- `POST /api/users/auth/token`

### Product Service

- `POST /api/products`
- `GET /api/products`
- `GET /api/products/{id}`
- `PUT /api/products/{id}`
- `DELETE /api/products/{id}`
- `PATCH /api/products/{id}/stock`
- `GET /api/products/{id}/availability?quantity=1`

### Order Service

- `POST /api/orders`
- `GET /api/orders?userId=...`
- `PATCH /api/orders/{id}/status`

### Notification Service

- `GET /api/notifications`
- `POST /api/notifications/internal`

## Тесты

Добавлены примеры:

- Unit (Mockito): `user-service`, `product-service`, `order-service`, `notification-service` (5+ тестов в каждом бизнес-сервисе)
- Integration (Controller → DB): `user-service`, `product-service`, `order-service`, `notification-service`
- API tests: статусы/JSON/ошибки в интеграционных наборах
- Fault tolerance: `OrderFallbackTest` (fallback)

Запуск тестов:

```bash
mvn clean test
```

## CI/CD (GitHub Actions)

Workflow: `.github/workflows/ci-cd.yml`

Pipeline делает:

1. `mvn clean test`
2. `mvn package -DskipTests`
3. Сборку Docker-образов
4. Публикацию в `ghcr.io` (только при успешных тестах)

## Dockerfile

У каждого сервиса свой `Dockerfile` с multi-stage сборкой (builder stage + runtime stage) и запуском готового fat-jar.

## Демо для защиты проекта

1. Архитектурная схема — в README (mermaid)
2. Запуск через Docker Compose — `mvn -B package -DskipTests && docker-compose up --build -d`
3. Запуск в Kubernetes — `kubectl apply -f k8s/manifests.yaml`
4. Отказ сервиса — остановка `product-service` и проверка реакции `order-service`
5. Circuit Breaker — fallback в `order-service`
6. Swagger UI — ссылки выше
7. CI/CD — workflow `ci-cd.yml`
8. Метрики — `/actuator/prometheus`, Prometheus на `:9090`
ci demo
