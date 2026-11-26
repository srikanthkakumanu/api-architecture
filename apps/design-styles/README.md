# design-styles

A small Spring Boot project that implements the same **Order** use case in several architecture styles, so they can be compared side by side. The written tutorial is [Design Styles](../../docs/architecture/design-styles.md).

- **DDD** (Domain-Driven Design): `com.arch.design.ddd`
- **FDD** (Feature-Driven Design, vertical slices): `com.arch.design.fdd`
- **DDD + FDD** combined: `com.arch.design.ddd_fdd`
- **Clean Architecture**: `com.arch.design.cleancode`
- **Hexagonal Architecture**: `com.arch.design.hexagonal`

The implementations are completely independent. They share no code, use different URLs, and store data in different tables.

## Tech stack

| | |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 4.1.2 (Web MVC, Data JPA) |
| Database | H2 (file based, with the H2 console enabled) |
| Build | Gradle (Groovy DSL) |
| Tests | JUnit Jupiter, Spring MockMvc |
| Config | YAML (`application.yml`) |

## Getting started

Requirements: JDK 17.

```bash
./gradlew test
```

```bash
./gradlew bootRun
```

The app starts on `http://localhost:8080`.

## Project structure

```
app/src/main/java/com/arch/
├── App.java                          # Spring Boot entry point
└── design/
    ├── ddd/                          # Domain-Driven Design
    │   ├── domain/                   # Order (aggregate root), OrderLine, Money, OrderStatus,
    │   │                             # DomainException, OrderRepository (port). No framework code.
    │   ├── application/              # OrderService (use cases), OrderNotFoundException
    │   ├── infra/                    # JPA entities, Spring Data repository, repository adapter
    │   └── api/                      # OrderController, ApiExceptionHandler
    └── fdd/                          # Feature-Driven Design
        ├── shared/                   # entities, repository, OrderResponse, exceptions
        ├── placeorder/               # request + handler + controller
        ├── cancelorder/
        ├── shiporder/
        └── vieworder/
```

### DDD: organized around the domain

Dependencies point inward: `api` and `infra` depend on `application`, which depends on `domain`. The domain depends on nothing.

- `Order` is the aggregate root and enforces the business rules (no empty orders, no changes after placing, shipped orders cannot be cancelled, at most 20 lines).
- `OrderRepository` is an interface owned by the domain. `infra` implements it and maps between the domain model and the JPA entities.
- Domain unit tests need no Spring context.

### FDD: organized around features

Each feature folder holds everything it needs: request, handler (validation, rules, persistence) and controller. Features do not import each other; they only use `shared`.

- Entities are plain data holders. Rules live in the feature handlers.
- Adding or removing a feature touches a single folder.

## REST API

| Action | DDD | FDD |
|---|---|---|
| Place order | `POST /orders` | `POST /fdd/orders` |
| Get order | `GET /orders/{id}` | `GET /fdd/orders/{id}` |
| List orders | n/a | `GET /fdd/orders` |
| Ship order | `POST /orders/{id}/ship` | `POST /fdd/orders/{id}/ship` |
| Cancel order | `POST /orders/{id}/cancel` | `POST /fdd/orders/{id}/cancel` |

Example request:

```bash
curl -X POST http://localhost:8080/orders -H "Content-Type: application/json" -d '{"customerId":"c-1","lines":[{"productId":"p-1","quantity":2,"unitPrice":10.00}]}'
```

Error responses use the shape `{"error": "message"}`:

- `422` when a business rule is violated
- `404` when the order does not exist

## Database

The default configuration in `app/src/main/resources/application.yml` uses a file-based H2 database:

```
jdbc:h2:file:./data/ordersdb
```

- Tables are created and updated automatically (`ddl-auto: update`) and data survives restarts. The `data/` folder is git-ignored.
- DDD uses the tables `orders` and `order_lines`. FDD uses `fdd_orders` and `fdd_order_lines`.
- Change the path in `application.yml` to match your machine.

### H2 console

Open `http://localhost:8080/h2-console` and log in with:

| Field | Value |
|---|---|
| JDBC URL | the same URL as in `application.yml` |
| User Name | `sa` |
| Password | *(empty)* |

The default form value (`jdbc:h2:~/test`) will fail with "Database not found". Always replace it with the URL above.

## DDD vs FDD at a glance

| | DDD | FDD |
|---|---|---|
| Organized by | Layer, around a domain model | Feature |
| Business rules in | `Order` aggregate | Each feature handler |
| Add a feature | Touches several layers | Adds one folder |
| Change a shared rule | One place (the aggregate) | Every feature that uses it |
| Best for | Complex, long-lived domains | CRUD-heavy apps, fast delivery |

## Tests

```bash
./gradlew test
```

- `OrderTest`: pure domain unit tests (DDD)
- `OrderApiTest`: DDD end to end through MockMvc and H2
- `FddOrderApiTest`: all FDD features end to end
- `AppTest`: application context loads
