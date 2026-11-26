<a id="top"></a>

# Tutorial: DDD vs Feature-Driven Design vs Clean Architecture vs Hexagonal Architecture

## Table of Contents

1. [Domain-Driven Design (DDD) vs Feature-Driven Design (FDD)](#s1)
2. [Core differences](#s2)
3. [Structure 1: DDD (layered, organized around the domain)](#s3)
4. [Structure 2: Feature-driven (vertical slices)](#s4)
5. [Contrast: the same change in each style](#s5)
6. [They can be combined (a common pragmatic choice)](#s6)
7. [When to choose which](#s7)
8. [How the layers depend on each other](#s8)
9. [How FDD differs from the DDD code](#s9)
10. [How the combined style works](#s10)
11. [Clean Architecture](#s11)
12. [How Clean Architecture differs from DDD and FDD](#s12)
13. [How the Clean Architecture code works](#s13)
14. [Hexagonal Architecture (Ports and Adapters)](#s14)
15. [How Hexagonal differs from Clean Architecture, DDD and FDD](#s15)
16. [How the Hexagonal code works](#s16)
17. [Comparing DDD, FDD, Clean Architecture and Hexagonal Architecture](#s17)

---

<a id="s1"></a>

## 1. Domain-Driven Design (DDD) vs Feature-Driven Design (FDD)

These two are often compared, but they answer different questions:

- **DDD** is about modeling the business. Its question is "what are the concepts and rules of the business, and how do we express them in code?"
- **Feature-driven structure** (also called "vertical slice" or "feature folders") is about organizing code. Its question is "how do we group code so that one feature's code lives together?"

Note that "Feature-Driven Development" is also a formal Agile process (Coad, 1997). Most developers who say "feature-driven design" mean feature-based code organization, so that is what this tutorial covers.

[Back to top](#top)

---

<a id="s2"></a>

## 2. Core differences

| | Domain-Driven Design | Feature-Driven (feature slices) |
|---|---|---|
| **Primary unit** | Bounded context, aggregate, entity | Feature or use case |
| **Starting point** | Business language and rules | User-facing capability |
| **Organizes by** | Domain concept, then technical layer | Feature, with all layers inside |
| **Business logic lives in** | Domain model (entities, value objects) | Often in the feature's handler or service |
| **Best for** | Complex, rule-heavy, long-lived domains | CRUD-heavy apps, fast delivery, small teams |
| **Cost** | More ceremony, steeper learning curve | Logic can get duplicated across features |
| **Coupling** | Low between contexts, high cohesion in the domain | Low between features, but shared domain concepts can drift |

[Back to top](#top)

---

<a id="s3"></a>

## 3. Structure 1: DDD (layered, organized around the domain)

This is the structure in the project, under `app/src/main/java/com/arch/design/ddd`:

```
com/arch/design/ddd/
├── domain/                           # Pure business logic, no Spring or JPA
│   ├── Order.java                    # Aggregate root
│   ├── OrderLine.java                # Entity inside the aggregate
│   ├── Money.java                    # Value object (record)
│   ├── OrderStatus.java              # Enum
│   ├── DomainException.java          # Invariant violation
│   └── OrderRepository.java          # Repository interface (port)
├── application/                      # Use cases, orchestration
│   ├── OrderService.java             # Place, cancel, ship, get
│   └── OrderNotFoundException.java
├── infra/                            # Database adapters
│   ├── OrderEntity.java              # JPA model (table orders)
│   ├── OrderLineEntity.java          # JPA model (table order_lines)
│   ├── OrderJpaRepository.java       # Spring Data repository
│   └── JpaOrderRepositoryAdapter.java  # Implements OrderRepository, maps both ways
└── api/                              # REST layer
    ├── OrderController.java          # /orders endpoints and DTO records
    └── ApiExceptionHandler.java      # DomainException → 422, not found → 404
```

Tests: `OrderTest` (pure domain, no Spring) and `OrderApiTest` (end to end through H2).

### Key rules

- Dependencies point inward: `infra` and `api` depend on `application`, which depends on `domain`. `domain` depends on nothing.
- `Order` enforces its own invariants (for example "can't add a line to a placed order"), so the rules are not scattered in services.
- The domain model and the JPA entities are separate classes, so persistence annotations never leak into the domain.
- In a larger system each bounded context gets its own copy of this structure, and "Customer" in Billing is not the same class as "Customer" in Ordering. This project has one context: Ordering.

[Back to top](#top)

---

<a id="s4"></a>

## 4. Structure 2: Feature-driven (vertical slices)

This is the structure in the project, under `app/src/main/java/com/arch/design/fdd`:

```
com/arch/design/fdd/
├── placeorder/                       # Feature: place an order
│   ├── PlaceOrderRequest.java
│   ├── PlaceOrderHandler.java        # Validation, rules and persistence
│   └── PlaceOrderController.java     # POST /fdd/orders
├── cancelorder/                      # Feature: cancel an order
│   ├── CancelOrderHandler.java
│   └── CancelOrderController.java    # POST /fdd/orders/{id}/cancel
├── shiporder/                        # Feature: ship an order
│   ├── ShipOrderHandler.java
│   └── ShipOrderController.java      # POST /fdd/orders/{id}/ship
├── vieworder/                        # Feature: view one or all orders
│   ├── ViewOrderHandler.java
│   └── ViewOrderController.java      # GET /fdd/orders and /fdd/orders/{id}
└── shared/                           # Only what every feature needs
    ├── FddOrder.java                 # Anemic JPA entity (table fdd_orders)
    ├── FddOrderLine.java             # Anemic JPA entity (table fdd_order_lines)
    ├── FddOrderRepository.java       # Spring Data repository, used by handlers directly
    ├── OrderStatus.java
    ├── OrderResponse.java            # Response shape shared by the features
    ├── BusinessRuleException.java
    ├── ResourceNotFoundException.java
    └── FddExceptionHandler.java      # Limited to the fdd package
```

Test: `FddOrderApiTest` covers all four features end to end.

### Key rules

- Everything needed for "place an order" (request, validation, rules, data access, endpoint) is in one folder.
- Features don't import each other. They only use `shared`. Adding or removing a feature touches one folder.
- The entities are plain data holders. Each handler owns its own business rules.
- Each slice can choose its own approach: a simple repository call in one, a richer model in another.

[Back to top](#top)

---

<a id="s5"></a>

## 5. Contrast: the same change in each style

*"Add a new discount rule for orders over $500."*

- **DDD:** Edit `domain/Order.java` (for example its `total()` method) or add a discount value object next to `Money`. The rule lives in one place and every use case benefits.
- **Feature-driven:** Edit `placeorder/PlaceOrderHandler.java` and any other feature that calculates totals. In this project the total is computed in `shared/OrderResponse.java`, so you must make sure the rule is shared or kept consistent.
- **Combined:** Edit `both/ordering/domain/Order.java`. Every feature slice calls the aggregate, so the rule applies everywhere without touching a handler.
- **Clean Architecture:** Edit `cleancode/entity/Order.java`. Every interactor uses the entity, so the rule applies to all use cases. If the rule is specific to one action, edit that interactor instead, for example `PlaceOrderInteractor`.
- **Hexagonal:** Edit `hexagonal/domain/Order.java`. `OrderService` and every adapter go through the domain model, so the rule applies everywhere.

*"Add a new 'reorder' capability."*

- **DDD:** Touch `domain` (a method on `Order`), `application` (`OrderService`) and `api` (`OrderController`) across several packages.
- **Feature-driven:** Add one new package, `fdd/reorder/`, with a handler and a controller.
- **Combined:** Add one new package, `both/ordering/features/reorder/`, with a handler and a controller. Add a method to `Order` only if the reorder needs a new business rule.
- **Clean Architecture:** Add a new use-case package, `cleancode/usecase/reorder/`, with a request, an input boundary and an interactor. Then add an endpoint in `CleanOrderController` and a bean in `CleanArchitectureConfig`.
- **Hexagonal:** Add a new inbound port in `hexagonal/application/port/in/`, implement it in `OrderService`, and expose it in `OrderWebAdapter`. Add an outbound port and adapter only if the reorder needs a new external dependency.

[Back to top](#top)

---

<a id="s6"></a>

## 6. They can be combined (a common pragmatic choice)

DDD for the model and feature folders for the application layer works well. The project contains a full working example under `app/src/main/java/com/arch/design/both`:

```
com/arch/design/both/ordering/                   # Bounded context (DDD)
├── domain/                                      # Rich model, no Spring or JPA
│   ├── Order.java                               # Aggregate root with all the business rules
│   ├── OrderLine.java, Money.java, OrderStatus.java
│   ├── DomainException.java, OrderNotFoundException.java
│   └── OrderRepository.java                     # Port
├── infra/                                       # BothOrderEntity, BothOrderLineEntity,
│                                                # BothOrderJpaRepository, BothOrderRepositoryAdapter
├── features/                                    # Vertical slices (feature-driven)
│   ├── placeorder/   PlaceOrderRequest, PlaceOrderHandler, PlaceOrderController   POST /both/orders
│   ├── cancelorder/  CancelOrderHandler, CancelOrderController                    POST /both/orders/{id}/cancel
│   ├── shiporder/    ShipOrderHandler, ShipOrderController                        POST /both/orders/{id}/ship
│   └── vieworder/    ViewOrderHandler, ViewOrderController                        GET /both/orders and /both/orders/{id}
└── shared/                                      # OrderResponse, BothExceptionHandler
```

Tests: `OrderTest` (pure aggregate tests, no Spring) and `BothOrderApiTest` (all four features end to end through H2). Section 10 explains how it works.

[Back to top](#top)

---

<a id="s7"></a>

## 7. When to choose which

- **Choose DDD** when the business rules are complex and change often, several teams work on one system, or you expect to split into services later (bounded contexts become service boundaries).
- **Choose feature-driven** for CRUD-heavy or dashboard-style apps, small teams, or when speed of delivery and easy deletion of features matter more than a rich model.
- **Combine them** when you have a complex core domain but want use cases to stay easy to find and change.
- **Choose Clean Architecture** when frameworks, databases or delivery mechanisms must stay replaceable, and you want use cases testable without Spring or a database. See sections 11 to 13.
- **Choose Hexagonal** when the application talks to several external systems (databases, message brokers, email, other APIs, several kinds of clients) and you want each one to be a replaceable plug. See sections 14 to 16.

[Back to top](#top)

---

<a id="s8"></a>

## 8. How the layers depend on each other

In the DDD example project (`com.arch.design.ddd`), the four packages depend on each other like this:

```
api ──► application ──► domain ◄── infra
                         (no outward dependencies)
```

- **`Order` owns the rules.** It rejects an empty order, adding lines after placing, cancelling a shipped order, and more than 20 lines. The service only loads the order, calls a method and saves it.
- **The domain imports no framework.** `OrderRepository` is an interface in `domain`, and `JpaOrderRepositoryAdapter` implements it in `infra`.
- **Persistence is mapped separately.** `OrderEntity` is not `Order`, so JPA annotations never leak into the domain. The cost is the mapping code in the adapter.
- **Tests match the layers.** `OrderTest` checks the rules with no Spring context, which is the main payoff of DDD. `OrderApiTest` goes through all layers to H2.

Project layout:

```
com/arch/design/ddd/
├── api/             OrderController, ApiExceptionHandler
├── application/     OrderService, OrderNotFoundException
├── domain/          Order, OrderLine, Money, OrderStatus, DomainException, OrderRepository
└── infra/           OrderEntity, OrderLineEntity, OrderJpaRepository, JpaOrderRepositoryAdapter
```

[Back to top](#top)

---

<a id="s9"></a>

## 9. How FDD differs from the DDD code

The FDD example project (`com.arch.design.fdd`) implements the same use case with feature slices:

```
com/arch/design/fdd/
├── shared/                     # only what every feature truly needs
│   ├── FddOrder, FddOrderLine  # anemic JPA entities (tables fdd_orders, fdd_order_lines)
│   ├── FddOrderRepository      # Spring Data repository, used directly by handlers
│   ├── OrderStatus, OrderResponse
│   ├── BusinessRuleException, ResourceNotFoundException
│   └── FddExceptionHandler     # limited to the fdd package
├── placeorder/   PlaceOrderRequest, PlaceOrderHandler, PlaceOrderController   POST /fdd/orders
├── cancelorder/  CancelOrderHandler, CancelOrderController                    POST /fdd/orders/{id}/cancel
├── shiporder/    ShipOrderHandler, ShipOrderController                        POST /fdd/orders/{id}/ship
└── vieworder/    ViewOrderHandler, ViewOrderController                        GET /fdd/orders and /fdd/orders/{id}
```

Differences from the DDD code:

- **Rules live in the feature.** Each handler holds its own validation and rules, for example "only a placed order can be shipped". There is no rich `Order` aggregate.
- **Entities are plain data holders.** They have getters and setters and no behavior.
- **Features don't import each other.** They share only the `shared` package.
- **Deleting a feature is deleting one folder.** `shiporder/` is self-contained apart from `shared`.

Keeping the two implementations apart in one Spring app:

- **URLs:** `/fdd/orders`, against `/orders` for DDD.
- **Tables:** `fdd_orders` and `fdd_order_lines`, against `orders` and `order_lines`.
- **Class names:** entities, repository and error handler use `Fdd`-prefixed or distinct names, so the Spring beans and JPA entity names don't clash with DDD's.
- **Error handling:** `FddExceptionHandler` only applies to fdd controllers.

One trade-off: all four features share `OrderResponse` and the entities. Fully separate per-feature responses would mean four near-identical copies.

[Back to top](#top)

---

<a id="s10"></a>

## 10. How the combined style works

The combined example (`com.arch.design.both`) takes the best of each style: the rich domain model from DDD and the feature slices from feature-driven design. The dependencies look like this:

```
features/placeorder   ┐
features/cancelorder  │
features/shiporder    ├──► domain ◄── infra
features/vieworder    ┘     (Order, Money, OrderRepository)
          │
          └──► shared (OrderResponse)
```

- **The aggregate owns the rules.** `Order` rejects an empty order, adding lines after placing, cancelling a shipped order, and more than 20 lines. Handlers contain no rules.
- **Handlers only orchestrate.** `CancelOrderHandler` loads the order, calls `order.cancel()` and saves it. `PlaceOrderHandler` calls `Order.draft()`, `addLine()` and `place()`.
- **Features are slices.** Each folder holds its own controller and handler, and features do not import each other. Adding a capability is adding a folder.
- **The domain stays pure.** `domain` imports no Spring or JPA. `infra` implements `OrderRepository` and maps between `Order` and the JPA entities.
- **The slices use the port directly.** There is no application service layer between the controller and the repository.

How the three examples compare:

| | `ddd` | `fdd` | `both` |
|---|---|---|---|
| Organized by | Layer | Feature | Feature slices on a domain model |
| Rules live in | `Order` aggregate | Each handler | `Order` aggregate |
| Entities | Separate domain model and JPA entities | Anemic JPA entities only | Separate domain model and JPA entities |
| Use case code | `OrderService` | One handler per feature | One handler per feature |
| Add a capability | Several packages | One folder | One folder |
| Change a shared rule | One place | Every affected handler | One place |
| URLs | `/orders` | `/fdd/orders` | `/both/orders` |
| Tables | `orders`, `order_lines` | `fdd_orders`, `fdd_order_lines` | `both_orders`, `both_order_lines` |

The three implementations are kept apart in one Spring app: separate URLs and tables, `Both`-prefixed entity and repository names, explicit bean names such as `bothPlaceOrderHandler` for the handlers and controllers, and a `BothExceptionHandler` limited to the `both` package.

The cost of the combined style is the mapping code in the infra adapter and the extra domain classes, which a simple CRUD feature may not need.

[Back to top](#top)

---

<a id="s11"></a>

## 11. Clean Architecture

"Clean Code" is Robert C. Martin's book about writing readable code. The architecture is called **Clean Architecture** (2012, expanded in his 2017 book of that name). It is a way to arrange code so that business rules do not depend on frameworks, databases or the UI.

### The core idea: the dependency rule

Picture concentric circles. Source code dependencies may only point inward:

```
┌─────────────────────────────────────────────────────┐
│ Frameworks & Drivers   Spring, JPA, H2, web, UI     │
│  ┌───────────────────────────────────────────────┐  │
│  │ Interface Adapters  controllers, presenters,  │  │
│  │                     repository implementations│  │
│  │  ┌─────────────────────────────────────────┐  │  │
│  │  │ Use Cases   application-specific rules  │  │  │
│  │  │  ┌───────────────────────────────────┐  │  │  │
│  │  │  │ Entities  enterprise business     │  │  │  │
│  │  │  │           rules                   │  │  │  │
│  │  │  └───────────────────────────────────┘  │  │  │
│  │  └─────────────────────────────────────────┘  │  │
│  └───────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────┘
        dependencies point inward  ──►
```

- **Entities:** core business objects and rules, such as `Order` and `Money`.
- **Use cases:** one class per application action, such as `PlaceOrderInteractor`. They orchestrate entities.
- **Interface adapters:** convert data between the use cases and the outside world: controllers, presenters, gateway implementations.
- **Frameworks and drivers:** Spring, JPA, the database, the web server. These are details.

An inner circle never imports an outer one. When a use case needs to save data, it declares an interface (a gateway or port) and the outer circle implements it. This is dependency inversion.

### What it is trying to achieve

- **Independent of frameworks:** Spring is a tool, not the foundation.
- **Testable:** use cases run without the web, the database or Spring.
- **Independent of the database and UI:** swap H2 for another database or REST for a message queue without touching business code.

[Back to top](#top)

---

<a id="s12"></a>

## 12. How Clean Architecture differs from DDD and FDD

| | Clean Architecture | DDD | Feature-driven (FDD) |
|---|---|---|---|
| **Main question** | In which direction do dependencies point? | How do we model the business? | How do we group code? |
| **Kind of thing** | Architecture style (a rule about dependencies) | Design approach (modeling and language) | Code organization (vertical slices) |
| **Organizes by** | Concentric layers | Bounded context, then layers | Feature |
| **Defines** | Layers, boundaries, ports and adapters, one class per use case | Aggregates, value objects, domain events, ubiquitous language, bounded contexts | Nothing about internals |
| **Business rules in** | Entities (enterprise rules) and use cases (application rules) | The domain model, mainly aggregates | Each feature's handler (in pure FDD) |
| **Needs a domain expert?** | No | Yes, it is central | No |
| **Scope** | One application | Can span several contexts and teams | One application |
| **Risk** | Many small classes and interfaces, boilerplate | Over-modeling a simple domain | Duplicated rules across features |

### How they relate

They answer different questions and combine well:

- **Clean Architecture** gives the dependency rule and the ring layout.
- **DDD** fills the inner rings with a well-modeled domain and gives the language and boundaries.
- **Feature slicing** can organize the use-case ring, one folder per use case.

The `ddd` package already follows the dependency rule, so it is close to Clean Architecture. The `fdd` package does not: its handlers use Spring Data repositories and JPA entities directly, so business logic depends on the framework.

### Mapping to the code in this project

| Clean Architecture | `ddd` | `fdd` | `both` | `cleancode` |
|---|---|---|---|---|
| Entities | `Order`, `OrderLine`, `Money` | none (anemic JPA entities) | `Order`, `OrderLine`, `Money` | `entity/Order`, `OrderLine`, `Money` |
| Use cases | `OrderService` | one handler per feature | one handler per feature | one interactor per use case |
| Input and output boundaries | none | none | none | yes |
| Presenters | none (controller maps to DTO) | none | none | `OrderPresenter`, `OrderListPresenter` |
| Interface adapters | `OrderController`, `JpaOrderRepositoryAdapter` | controllers | controllers, `BothOrderRepositoryAdapter` | `adapter/web`, `adapter/persistence` |
| Gateway interface | `OrderRepository` | not used | `OrderRepository` | `OrderGateway` (owned by `usecase`) |
| Use cases free of Spring | no (`@Service`) | no | no | yes |
| URLs | `/orders` | `/fdd/orders` | `/both/orders` | `/clean/orders` |
| Tables | `orders`, `order_lines` | `fdd_orders`, `fdd_order_lines` | `both_orders`, `both_order_lines` | `clean_orders`, `clean_order_lines` |

[Back to top](#top)

---

<a id="s13"></a>

## 13. How the Clean Architecture code works

The example is in `app/src/main/java/com/arch/design/cleancode`:

```
com/arch/design/cleancode/
├── entity/                          # Ring 1: enterprise rules, plain Java
│   └── Order, OrderLine, Money, OrderStatus, BusinessRuleException
├── usecase/                         # Ring 2: application rules, plain Java, no Spring annotations
│   ├── port/OrderGateway            # persistence interface owned by this ring
│   ├── common/                      # OrderResult, OrderOutputBoundary, OrderListOutputBoundary,
│   │                                # OrderNotFoundException
│   ├── placeorder/                  # PlaceOrderRequest, PlaceOrderInputBoundary, PlaceOrderInteractor
│   ├── cancelorder/                 # same three files
│   ├── shiporder/                   # same three files
│   ├── vieworder/                   # same three files
│   └── listorders/                  # ListOrdersInputBoundary, ListOrdersInteractor
├── adapter/                         # Ring 3: interface adapters
│   ├── web/                         # CleanOrderController, OrderPresenter, OrderListPresenter,
│   │                                # OrderViewModel, CleanExceptionHandler
│   └── persistence/                 # CleanOrderEntity, CleanOrderLineEntity,
│                                    # CleanOrderJpaRepository, JpaOrderGateway
└── config/CleanArchitectureConfig   # Ring 4: wires interactors to the gateway
```

Tests: `OrderTest` (entity rules, no Spring), `InteractorTest` (use cases against an in-memory gateway, with no Spring, database or web) and `CleanOrderApiTest` (the whole stack through H2).

### How one request flows

Placing an order, `POST /clean/orders`:

```
CleanOrderController            builds a PlaceOrderRequest and a new OrderPresenter
        │ execute(request, presenter)          (calls the PlaceOrderInputBoundary)
        ▼
PlaceOrderInteractor            Order.draft() → addLine() → place()   (entities enforce the rules)
        │ gateway.save(order)                  (calls the OrderGateway interface)
        ▼
JpaOrderGateway                 maps Order to CleanOrderEntity and saves it with Spring Data JPA
        │ returns Order
        ▼
PlaceOrderInteractor            output.present(OrderResult.from(order))
        │
        ▼
OrderPresenter                  formats OrderResult into OrderViewModel, for example "25.50 USD"
        │
        ▼
CleanOrderController            returns presenter.viewModel() as JSON
```

### Key points

- **One interactor per use case.** Each has an input boundary the controller calls and an output boundary the use case calls. Interactors carry no Spring annotations, and `CleanArchitectureConfig` creates them as beans.
- **Presenters format the output.** The use case returns plain `OrderResult` data. `OrderPresenter` turns it into `OrderViewModel`. The other examples return the number only, so the `total` here reads `"25.50 USD"`.
- **The gateway is owned by the use-case ring.** `OrderGateway` lives in `usecase.port`, and `JpaOrderGateway` implements it from the outer ring, so the dependency points inward.
- **Entities never leave the use case.** Use cases hand `OrderResult`, not `Order`, to the outside.
- **Presenters are per request.** The controller creates one for each call and passes it into the interactor, so it can hold the result without being shared between requests.
- **The domain model is separate from JPA.** `Order` and `CleanOrderEntity` are different classes, and `JpaOrderGateway` maps between them.

### Keeping it apart from the other examples

- **URLs:** `/clean/orders`.
- **Tables:** `clean_orders` and `clean_order_lines`.
- **Names:** `Clean`-prefixed entity and repository classes, explicit bean names such as `cleanOrderController`, and a `CleanExceptionHandler` limited to the `cleancode` package.

### Trade-offs

- **More classes:** each use case needs a request, an input boundary and an interactor, plus the shared output boundaries and presenters. For simple CRUD this is a lot of ceremony.
- **Mapping code:** data is converted between entities, `OrderResult`, `OrderViewModel` and the JPA classes.
- **What you get back:** use cases and entities can be tested without Spring, and the framework and database can be replaced without touching business code.

[Back to top](#top)

---

<a id="s14"></a>

## 14. Hexagonal Architecture (Ports and Adapters)

Hexagonal Architecture was proposed by Alistair Cockburn in 2005. The idea is to keep the application core isolated, and to let everything outside it plug in through **ports** and **adapters**. The hexagon shape is only a drawing convention; it has nothing to do with six sides.

### The core idea

```
   Driving side (primary)                         Driven side (secondary)
   they call the application                      the application calls them

 ┌──────────────┐                                           ┌────────────────────┐
 │ REST adapter │──► [ inbound port ]   ┌───────────┐   [ outbound port ] ──► │ Database adapter   │
 └──────────────┘                       │           │                          └────────────────────┘
 ┌──────────────┐                       │ APPLICATION│                         ┌────────────────────┐
 │ CLI / queue /│──► [ inbound port ]   │   CORE    │   [ outbound port ] ──► │ Notification       │
 │ test adapter │                       │ (domain)  │                          │ adapter (log/email)│
 └──────────────┘                       └───────────┘                          └────────────────────┘
```

- **Application core:** the domain model and the use cases. It knows nothing about HTTP, SQL or message brokers.
- **Port:** an interface owned by the core that describes a conversation with the outside.
  - **Inbound (driving) port:** how the outside asks the core to do something, for example `PlaceOrderUseCase`.
  - **Outbound (driven) port:** what the core needs from the outside, for example `SaveOrderPort`.
- **Adapter:** the technology-specific code that plugs into a port.
  - **Inbound (driving) adapter:** calls an inbound port, for example a REST controller, a CLI or a test.
  - **Outbound (driven) adapter:** implements an outbound port, for example a JPA repository or an email sender.

The rule is the same as in Clean Architecture: the core never depends on adapters. Adapters depend on the core's ports.

### What it is trying to achieve

- **Replaceable technology:** swap a database, a message broker or the web layer without touching the core.
- **Many adapters per port:** the same core can be driven by REST, a command line and tests at once.
- **Easy testing:** drive the core through its inbound ports with in-memory outbound adapters, with no web server or database.

[Back to top](#top)

---

<a id="s15"></a>

## 15. How Hexagonal differs from Clean Architecture, DDD and FDD

| | Hexagonal | Clean Architecture | DDD | Feature-driven (FDD) |
|---|---|---|---|---|
| **Main question** | How does the core talk to the outside world? | In which direction do dependencies point? | How do we model the business? | How do we group code? |
| **Kind of thing** | Architecture style (ports and adapters) | Architecture style (dependency rule) | Design approach | Code organization |
| **Central picture** | A core with ports on the left and right | Concentric rings | Bounded contexts and aggregates | Vertical slices |
| **Distinguishes** | Driving side vs driven side | Entities, use cases, adapters, frameworks | Domain concepts | Features |
| **Prescribes inside the core** | Nothing | Entities plus one interactor per use case | Aggregates, value objects, events | Nothing |
| **Typical naming** | `port.in`, `port.out`, `adapter.in`, `adapter.out` | `entity`, `usecase`, `adapter` | `domain`, `application`, `infra` | One folder per feature |
| **Risk** | Many small port interfaces | Many small classes and boundaries | Over-modeling a simple domain | Duplicated rules across features |

### How they relate

- **Hexagonal and Clean Architecture are close relatives.** Both keep the core independent and invert dependencies through interfaces. Clean Architecture adds more structure inside the core (entities and use cases in separate rings, input and output boundaries, presenters). Hexagonal says less about the inside and focuses on the edge.
- **Ports are the same idea as gateways.** An outbound port is what Clean Architecture calls a gateway interface. An inbound port is what it calls an input boundary.
- **Hexagonal and DDD combine well.** DDD gives the domain model inside the hexagon, and ports and adapters give the boundary around it.
- **Hexagonal and FDD answer different questions.** Folders can be organized by feature while still using ports and adapters.

### Mapping to the code in this project

| Concept | `ddd` | `cleancode` | `hexagonal` |
|---|---|---|---|
| Domain model | `domain/Order` | `entity/Order` | `domain/Order` |
| Inbound contract | none (controller calls `OrderService`) | `*InputBoundary` per use case | `port/in/*UseCase` and `*Query` |
| Use case code | `OrderService` | one `*Interactor` per use case | one `OrderService` implementing all inbound ports |
| Outbound contract | `OrderRepository` | `OrderGateway` | `SaveOrderPort`, `LoadOrderPort`, `OrderNotificationPort` |
| Inbound adapter | `OrderController` | `CleanOrderController` plus presenters | `OrderWebAdapter` |
| Outbound adapters | `JpaOrderRepositoryAdapter` | `JpaOrderGateway` | `OrderPersistenceAdapter`, `LoggingNotificationAdapter` |
| Presenters and boundaries | none | yes | none |
| Use case free of Spring | no | yes | no (`@Service`, `@Transactional`) |
| URLs | `/orders` | `/clean/orders` | `/hex/orders` |
| Tables | `orders`, `order_lines` | `clean_orders`, `clean_order_lines` | `hex_orders`, `hex_order_lines` |

[Back to top](#top)

---

<a id="s16"></a>

## 16. How the Hexagonal code works

The example is in `app/src/main/java/com/arch/design/hexagonal`:

```
com/arch/design/hexagonal/
├── domain/                              # Core: Order, OrderLine, Money, OrderStatus, DomainException
├── application/                         # Core: the inside of the hexagon
│   ├── OrderNotFoundException
│   ├── port/in/                         # Driving ports: PlaceOrderUseCase, CancelOrderUseCase,
│   │                                    # ShipOrderUseCase, GetOrderQuery, ListOrdersQuery
│   ├── port/out/                        # Driven ports: SaveOrderPort, LoadOrderPort, OrderNotificationPort
│   └── service/OrderService             # implements all five driving ports, uses only driven ports
└── adapter/
    ├── in/web/                          # OrderWebAdapter (REST), HexagonalExceptionHandler
    └── out/
        ├── persistence/                 # HexOrderEntity, HexOrderLineEntity, HexOrderJpaRepository,
        │                                # OrderPersistenceAdapter (implements Load and Save ports)
        └── notification/                # LoggingNotificationAdapter (implements OrderNotificationPort)
```

Tests:

- `OrderTest`: domain rules, no Spring.
- `OrderServiceTest`: the core runs through its ports with in-memory test adapters, with no Spring, database or web.
- `HexagonalOrderApiTest`: the whole stack through H2.

### How one request flows

Placing an order, `POST /hex/orders`:

```
OrderWebAdapter                 maps the JSON to a PlaceOrderCommand
        │ placeOrder(command)                  (calls the PlaceOrderUseCase inbound port)
        ▼
OrderService                    Order.draft() → addLine() → place()   (domain enforces the rules)
        │ saveOrder.save(order)                (calls the SaveOrderPort outbound port)
        ▼
OrderPersistenceAdapter         maps Order to HexOrderEntity and saves it with Spring Data JPA
        │ returns Order
        ▼
OrderService                    notifications.orderChanged(order)   (calls OrderNotificationPort)
        ▼
LoggingNotificationAdapter      logs "Order ... is now PLACED"
        │
        ▼
OrderWebAdapter                 maps the returned Order to a JSON response
```

### Key points

- **Inbound ports are small interfaces.** The web adapter depends on `PlaceOrderUseCase`, `CancelOrderUseCase` and so on, never on `OrderService` itself.
- **Outbound ports state what the core needs.** The core defines `SaveOrderPort`, `LoadOrderPort` and `OrderNotificationPort`. Adapters plug in.
- **One adapter can serve several ports.** `OrderPersistenceAdapter` implements both `LoadOrderPort` and `SaveOrderPort`.
- **There are two outbound adapters.** Replace `LoggingNotificationAdapter` with an email or message-broker adapter and the core does not change.
- **The core can be driven from anywhere.** The REST adapter and the test code call the same inbound ports.
- **The domain stays pure.** `Order` and its companions import no Spring or JPA. `OrderService` uses only port interfaces, but it carries `@Service` and `@Transactional`.
- **The domain model is separate from JPA.** `Order` and `HexOrderEntity` are different classes, and the persistence adapter maps between them.

### Keeping it apart from the other examples

- **URLs:** `/hex/orders`.
- **Tables:** `hex_orders` and `hex_order_lines`.
- **Names:** `Hex`-prefixed entity and repository classes, explicit bean names such as `hexagonalOrderService`, and a `HexagonalExceptionHandler` limited to the `hexagonal` package.

### Trade-offs

- **More interfaces:** each use case and each external dependency gets a port. For a small CRUD service that is a lot of ceremony.
- **Mapping code:** data is converted between domain objects, JSON DTOs and JPA entities.
- **What you get back:** technology choices are replaceable plugs, and the core is tested through its ports without Spring, a database or a web server.

[Back to top](#top)

---

<a id="s17"></a>

## 17. Comparing DDD, FDD, Clean Architecture and Hexagonal Architecture

The four are not four answers to the same question. DDD is about **modeling**, FDD is about **grouping**, and Clean and Hexagonal Architecture are about **dependencies**. That is why they combine so easily.

### At a glance

| | DDD | FDD (feature slices) | Clean Architecture | Hexagonal Architecture |
|---|---|---|---|---|
| **Origin** | Eric Evans, 2003 | Vertical slice / feature folders | Robert C. Martin, 2012 | Alistair Cockburn, 2005 |
| **Question it answers** | How do we model the business? | How do we group code? | Which way do dependencies point? | How does the core talk to the outside? |
| **Kind of thing** | Design approach | Code organization | Architecture style | Architecture style |
| **Central idea** | Rich domain model and ubiquitous language | Everything for one feature in one place | Dependencies point inward through rings | Core with ports, technology in adapters |
| **Organizes code by** | Bounded context, then layer | Feature | Concentric rings | Driving side and driven side |
| **Where business rules live** | Aggregates and value objects | Each feature handler | Entities plus interactors | Domain model plus application service |
| **Key building blocks** | Aggregate, entity, value object, repository, domain event | Handler, controller, request per feature | Entity, interactor, input and output boundary, presenter, gateway | Inbound port, outbound port, adapter, application service |
| **Dependency rule** | Domain depends on nothing | Features share only `shared` | Strict: only inward | Strict: core never depends on adapters |
| **Business logic depends on the framework?** | No | Yes (uses Spring Data and JPA entities directly) | No | Domain: no. Service: uses Spring annotations in this project |
| **Replace the database** | Edit the repository adapter | Touch every handler | Edit the gateway adapter | Edit the persistence adapter |
| **Add a capability** | Several layers | One folder | New use-case package plus wiring | New inbound port plus service method plus adapter |
| **Change a shared rule** | One place | Every affected handler | One place (entity) | One place (domain) |
| **Test the business logic without Spring** | Yes (domain) | No (handlers need the repository) | Yes (entities and interactors) | Yes (domain and, with fake ports, the service) |
| **Amount of structure** | Medium | Low | High | Medium to high |
| **Main risk** | Over-modeling a simple domain | Duplicated rules across features | Many small classes and boundaries | Many small port interfaces |
| **Best fit** | Complex, long-lived business rules | CRUD-heavy apps, fast delivery, small teams | Long-lived apps where frameworks must stay replaceable | Apps with many external systems or several kinds of clients |

### The same use case in this project

All five packages implement the same orders use case (place, cancel, ship, view, list). Only the shape differs.

| | `ddd` | `fdd` | `both` | `cleancode` | `hexagonal` |
|---|---|---|---|---|---|
| **Where "ship an order" lives** | `OrderService.shipOrder()` calls `Order.ship()` | `ShipOrderHandler` | `ShipOrderHandler` calls `Order.ship()` | `ShipOrderInteractor` calls `Order.ship()` | `OrderService.shipOrder()` calls `Order.ship()` |
| **Rule "only a placed order ships"** | `Order` | `ShipOrderHandler` | `Order` | `Order` | `Order` |
| **Persistence contract** | `OrderRepository` | none (Spring Data directly) | `OrderRepository` | `OrderGateway` | `SaveOrderPort`, `LoadOrderPort` |
| **Domain model separate from JPA** | Yes | No | Yes | Yes | Yes |
| **Output formatting** | Controller DTO | Shared `OrderResponse` | Shared `OrderResponse` | Presenter and view model | Web adapter DTO |
| **Extra outbound dependency shown** | none | none | none | none | `OrderNotificationPort` with a logging adapter |
| **Number of main types** | Fewest of the layered ones | Fewest overall | Few | Most | Many |
| **URLs** | `/orders` | `/fdd/orders` | `/both/orders` | `/clean/orders` | `/hex/orders` |

### Dependency direction

```
DDD                    domain ◄── application ◄── api
                         ▲
                       infra                       (domain depends on nothing)

FDD                    placeorder ─┐
                       cancelorder ├──► shared ──► Spring Data / JPA
                       shiporder   │              (features depend on the framework)
                       vieworder  ─┘

Clean Architecture     frameworks ──► adapters ──► use cases ──► entities
                                                               (only inward)

Hexagonal              adapter.in ──► port.in ──► core ◄── port.out ◄── adapter.out
                                                               (core owns both port sets)
```

### How they relate

- **Clean and Hexagonal are close relatives.** Both invert dependencies so the core is independent. Hexagonal focuses on the edge (ports and adapters) and says little about the inside. Clean Architecture also prescribes the inside (entities, then use cases, with boundaries and presenters).
- **DDD fills the core.** It does not say how to arrange dependencies; it tells you what a good domain model looks like. Use it inside a Clean or Hexagonal core.
- **FDD can organize any of them.** The `both` package puts feature slices on top of a DDD domain model. You can equally put one folder per use case inside a Clean or Hexagonal core.
- **Terms map onto each other.**

| Concept | DDD | Clean Architecture | Hexagonal |
|---|---|---|---|
| Business model | Aggregate, value object | Entity | Domain model |
| Contract the outside uses | Application service | Input boundary | Inbound port |
| Contract the core needs | Repository interface | Gateway interface | Outbound port |
| Technology plug | Infrastructure adapter | Interface adapter | Adapter |

### How to choose

| Your situation | Start with |
|---|---|
| Simple CRUD, a small team, need to deliver fast | FDD |
| Complex business rules that change often | DDD for the model |
| Frameworks, databases or delivery mechanisms must stay replaceable | Clean Architecture |
| Several external systems or several kinds of clients (REST, queue, CLI) | Hexagonal |
| Complex rules and many features to find and change easily | DDD domain model with FDD slices (the `both` example) |
| Large system that may be split into services later | DDD bounded contexts, each built as Clean or Hexagonal |

Practical rules of thumb:

- **Do not start with the heaviest structure.** If a feature is plain CRUD, feature slices are enough. Add a rich domain model when the rules justify it.
- **Pick one dependency style per application.** Clean and Hexagonal solve the same problem, so you rarely need both. Choose the one whose vocabulary your team prefers.
- **Keep the domain free of frameworks** in any style that has a domain model. That is what makes the business rules testable and the technology replaceable.
- **Let the structure grow with the domain.** Moving from FDD toward the combined style is easy: add a domain model and have the handlers call it.

[Back to top](#top)
