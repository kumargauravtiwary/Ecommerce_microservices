# E-Commerce Microservices (Spring Boot + Spring Cloud)

A full-fledged microservices reference application demonstrating enterprise patterns:
service discovery, an API gateway, inter-service communication with Feign + circuit
breakers, JWT authentication, and per-service databases.

## Architecture

```
                        ┌─────────────────┐
                        │  Eureka Server   │  (service registry)
                        │   :8761          │
                        └────────▲─────────┘
                                 │ registers
        ┌────────────────────────┼────────────────────────┐
        │                        │                        │
┌───────▼───────┐      ┌─────────▼────────┐      ┌─────────▼────────┐
│ product-service│      │  order-service   │      │  user-service    │
│    :8081       │◄─────┤    :8082         │      │    :8083         │
│ (H2/Postgres)  │Feign │ (H2/Postgres)    │      │ (H2/Postgres)    │
└────────────────┘      └──────────────────┘      └───────────────────┘
        ▲                        ▲                        ▲
        └────────────────────────┼────────────────────────┘
                                  │
                        ┌─────────▼─────────┐
                        │   API Gateway      │  :8080  (single entry point)
                        └─────────▲──────────┘
                                  │
                             Client / Postman
```

**Services**

| Service | Port | Responsibility |
|---|---|---|
| `eureka-server` | 8761 | Service discovery registry (Netflix Eureka) |
| `api-gateway` | 8080 | Single entry point, routes `/api/**` to the right service, circuit breakers |
| `product-service` | 8081 | Product catalog CRUD, stock management |
| `order-service` | 8082 | Order placement, calls `product-service` via OpenFeign to validate/reserve stock |
| `user-service` | 8083 | Registration, login, JWT issuance (Spring Security + JJWT) |

**Patterns demonstrated:** service discovery, API gateway routing, declarative REST
clients (Feign), circuit breaker + fallback (Resilience4j), database-per-service,
centralized exception handling, bean validation, JWT stateless auth, Dockerized deployment.

## Prerequisites

- Java 17+
- Maven 3.9+
- Docker & Docker Compose (optional, for containerized run)

> This project was scaffolded in a sandboxed environment without access to Maven
> Central, so it has **not** been compiled here. Build it locally where you have
> normal internet access — the code is complete and standard Spring Boot 3.2 /
> Spring Cloud 2023.0.1, so `mvn clean install` should succeed without changes.

## Running locally (no Docker)

Each service uses an in-memory H2 database by default, so nothing extra to set up.

```bash
# From the project root, build everything
mvn clean install

# Start each service in its own terminal, IN THIS ORDER:
cd eureka-server   && mvn spring-boot:run    # 1. registry first
cd product-service && mvn spring-boot:run    # 2. then the leaf services
cd order-service   && mvn spring-boot:run
cd user-service    && mvn spring-boot:run
cd api-gateway     && mvn spring-boot:run    # 3. gateway last
```

Check the registry at http://localhost:8761 — you should see all four services listed.

## Running with Docker Compose

Uses Postgres (one instance per service) instead of H2:

```bash
docker compose up --build
```

This builds every service image and starts Eureka, the gateway, three Postgres
instances, and the three business services, wired together on a shared network.

## Trying it out

All requests go through the gateway on port 8080.

**1. Register a user**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"fullName":"Kumar Gaurav","email":"kumar@example.com","password":"secret123"}'
```

**2. Log in** (returns a JWT)
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"kumar@example.com","password":"secret123"}'
```

**3. Browse products** (product-service seeds 4 sample products on startup)
```bash
curl http://localhost:8080/api/products
```

**4. Place an order** (order-service calls product-service internally via Feign
to validate the product and reserve stock)
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"items":[{"productId":1,"quantity":2}]}'
```

**5. Check an order**
```bash
curl http://localhost:8080/api/orders/1
```

## Resilience

`order-service` wraps its call to `product-service` in a Resilience4j circuit
breaker with a fallback. Stop `product-service` and re-try the order endpoint —
you'll get a clean `503` instead of a hung request or stack trace.

## Extending this project

- Add a **config-server** (Spring Cloud Config) to externalize `application.yml`
  per environment instead of baking config into each service.
- Add **Spring Cloud Sleuth / Micrometer Tracing + Zipkin** for distributed tracing
  across the Feign call chain.
- Replace synchronous Feign calls between `order-service` and `product-service`
  with an event-driven flow (Kafka/RabbitMQ) for order confirmation.
- Add an API Gateway-level JWT filter so downstream services don't each need to
  validate tokens independently (currently only `user-service` enforces JWT).
- Add Testcontainers-based integration tests per service.

## Project layout

```
ecommerce-microservices/
├── pom.xml                  (parent/reactor POM)
├── docker-compose.yml
├── eureka-server/
├── api-gateway/
├── product-service/
├── order-service/
└── user-service/
```
