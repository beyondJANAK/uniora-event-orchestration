# Backend Project Architecture and Coding Pattern

A reusable architecture and coding-standard guide derived from a real, working Spring Boot microservice platform. Every pattern in this document was confirmed against actual source code — representative file paths are cited as evidence. Domain examples are neutralized so the guide can seed **new microservice projects** and **modular monoliths** alike, serve as an onboarding document, and act as instructions for an AI coding assistant.

> Conventions used below
> - ✅ **Existing good implementation** — keep doing this.
> - ⚠️ **Existing weak/inconsistent implementation** — found in the code, documented honestly.
> - 🔧 **Refactored** — actually changed during this review (see §30 for the complete list).
> - 💡 **Recommended future standard** — the rule new code must follow.

---

## 1. Purpose

This document answers three questions:

1. **How is the platform built?** (architecture, request lifecycle, infrastructure)
2. **How is code written here?** (layering, DTOs, persistence, validation, errors, security)
3. **How do I add something new without inventing a new style?** (feature guide, checklists, decision tables)

The core philosophy, visible everywhere in the codebase:

- **Generic and centralized first.** Cross-cutting behavior (response envelope, pagination, soft delete, auditing, lookup, exception mapping, logging, messaging) lives once in a shared library; feature code only contains business logic.
- **Filter in the database, not in Java.** Lists, searches, and reports are SQL with all filtering/pagination pushed down (MyBatis + raw SQL).
- **One API for save and update.** A single `POST` endpoint with an optional `id` in the body handles both create and edit.
- **Body ⇒ POST, and only one input kind per endpoint.** If an endpoint accepts a request body it is a `@PostMapping`, and it should not *also* take path variables or request params. Reuse the shared generic DTOs (`SearchFilter`, `PaginationRequest`, `IDRequest`, …) instead of creating one-off request classes.
- **Audit everything at the database level**, enrich with application context (row-level triggers + JPA-written audit columns).

---

## 2. Architecture Overview

### 2.1 What actually exists

Nine Maven modules under one parent (`pom.xml` at repo root):

| Module | Port | Role |
|---|---|---|
| `config-server` | 8888 | Spring Cloud Config (native mode; YAML per service under `config-server/src/main/resources/configs/`) |
| `eureka-server` | 8761 | Service discovery |
| `gateway` | 8080 | Spring Cloud Gateway (WebFlux): routing, trace IDs, security headers, fallbacks |
| `auth-service` | 8090 | Authentication, users, roles, organizer verification, **audit-log read APIs** |
| `event-management-service` | — | The domain core: events, venues, tickets, bookings, payments, staff, feedback |
| `notification-service` | — | RabbitMQ consumer + templated email/in-app notifications |
| `object-storage-service` | 8092 | MinIO-backed file upload/download with presigned URLs |
| `reporting-service` | — | Read-only cross-domain reports (MyBatis aggregations) |
| `shared-library` | — | Everything generic (see §5). Every business service depends on it |

Backing infrastructure (`docker-compose.infra.yml`, `docker-compose.yml`): **PostgreSQL**, **Redis** (JWT blacklist), **RabbitMQ** (notification events), **MinIO** (files), Eureka, config-server.

### 2.2 Database ownership — the honest picture

⚠️ All five business services point at the **same PostgreSQL database** (`uniora_db`) — see the identical `datasource.url` in every `config-server/src/main/resources/configs/*.yaml`. `reporting-service` directly queries tables owned by other services (`events`, `bookings`, `payouts` in `reporting-service/.../mapper/ReportMapper.java`).

This is a **shared-database microservice topology** (sometimes called a distributed monolith). It is a legitimate early-stage trade-off — it makes the trigger-based audit log global and reporting trivial — but it must be stated honestly:

- Services are **deployment-isolated but not data-isolated**.
- Schema changes require cross-service coordination.
- 💡 **Future standard:** treat tables as *owned* by exactly one service (only the owner writes them). Readers either call the owner's API, or — as reporting does today — read-only SQL, accepted consciously. If/when true isolation is needed, split schemas first (`auth`, `event`, …) before splitting databases.

Each service tags its connections with `?ApplicationName=${spring.application.name}` in the JDBC URL — which is what populates `application_name` in the audit log (§16). ✅ Keep this in every new service.

### 2.3 Inter-service communication

- **Synchronous:** `WebClient` via shared `MonoWebClient` (`shared-library/.../utils/web_client/MonoWebClient.java`). Example: `event-management-service/.../client/AuthServiceClient.java` calls `GET /api/v1/internal/users/{id}` on auth-service. Internal endpoints live under `/api/v1/internal/**`, which is whitelisted (no JWT) — network-trust only (⚠️ see §35).
- **Asynchronous:** `NotificationPublisher.publish(NotificationEvent)` → RabbitMQ direct exchange → `notification-service/.../consumer/NotificationConsumer.java`. Queue/exchange names are constants in the shared `RabbitMQConfig`. Producers never know about channels/templates internals — they publish an event with a template name enum and variables map. ✅ This is the standard way to trigger side effects across services.

### 2.4 The same pattern as a monolith

Everything in this guide except Eureka/gateway/config-server applies unchanged to a modular monolith: `shared-library` becomes a `common` package (or Gradle/Maven module), each service becomes a feature module, RabbitMQ can be replaced by Spring application events, and `WebClient` clients become direct service-bean calls. See §26–§27.

---

## 3. Request Lifecycle

The actual flow of an authenticated request, end to end:

```mermaid
flowchart TD
    C[Client\nURN + deviceId + Bearer JWT headers] --> G[Gateway :8080\nRequestTracingFilter adds X-Trace-Id\nSecurityHeadersFilter\nPath prefix route + StripPrefix=1]
    G -->|lb://service via Eureka| F[JwtAuthFilter\nblacklist check via Redis,\nexpiry check, access-type check,\nsets AuthenticatedDetail principal]
    F --> S[SecurityFilterChain\nWHITELISTED_URLS permitAll,\nanyRequest authenticated]
    S --> I[AuthInterceptor\nvalidates URN + deviceId headers,\ncopies principal into request-scoped\nAuthenticatedUser bean]
    I --> K[Controller extends BaseController\n@Valid GlobalApiReq&lt;Req&gt; body + URN header]
    K --> V[Bean Validation on Request DTO]
    V --> B[Service\nLOG.info urn/class/method,\nEntityLookupUtil lookups,\nbusiness rules, ownership checks,\nNullAwareBeanUtils req->entity copy]
    B --> P{Persistence}
    P -->|simple CRUD| R[GenericRepo JPA\nsoft-delete aware findById/deleteById]
    P -->|lists, search, reports| M[MyBatis @Select + Page&lt;T&gt;\nall filtering in SQL]
    R --> D[(PostgreSQL\nrow triggers write audit_logs\nreading created_by/modified_by)]
    M --> D
    B --> N[NotificationPublisher\nRabbitMQ -> notification-service]
    B --> RES[Response DTO / PaginatedRes&lt;T&gt;\nvia PaginatedResHandler]
    RES --> W[GlobalApiRes&lt;T&gt; envelope\nsuccessResponse + messages.properties]
    B -.exception.-> E[CustomExceptionHandler\n@RestControllerAdvice -> GlobalApiRes error]
```

Key confirmations from code:

- Gateway strips one path segment: `/event/api/v1/...` → `/api/v1/...` (`configs/gateway.yaml`: `Path=/event/**`, `StripPrefix=1`).
- `JwtAuthFilter` (`shared-library/.../jwt/JwtAuthFilter.java`) only populates the SecurityContext for `type == "access"` tokens; other token types (staff OTP sessions) are validated by their own interceptor (`event-management-service/.../config/StaffAuthInterceptor.java`).
- `AuthInterceptor` runs *after* security, is skipped for `WHITELISTED_URLS` (`InterceptorConfig`), and fills the request-scoped `AuthenticatedUser` bean that services and JPA auditing consume.
- JPA auditing (`AuditorsInfo.auditorProvider()`) stamps `created_by` / `modified_by` from `AuthenticatedUser.getId()` — and the **database audit triggers read those columns back** to attribute row changes (§16). This is the linchpin connecting app identity to DB auditing.

---

## 4. Project Structure

### 4.1 Observed per-service layout (confirmed in all five business services)

```text
<service>/src/main/java/com/<org>/<service>/
├── client/          # WebClient wrappers for other services      (ems: AuthServiceClient)
├── config/          # Service-specific config & interceptors     (ems: StaffAuthInterceptor)
├── constants/       # ApiConstants extends GlobalApiConstants
├── controller/      # Thin @RestController extends BaseController
├── dto/req/         # Request DTOs (XxxReq, XxxFilterReq)
├── dto/res/         # Response DTOs (XxxRes, XxxListRes, XxxRow)
├── entity/          # JPA entities extending AuditActiveEntity / AuditEntity
├── enums/           # Service-local enums (EventStatus, BookingStatus, ...)
├── mapper/          # TWO kinds: MyBatis @Mapper interfaces (SQL) AND
│                    # static manual DTO mappers (MasterDataMapper)
├── repo/            # Spring Data repositories extending GenericRepo
├── scheduler/       # @Scheduled jobs (ems: TicketReservationScheduler, ...)
└── service/         # Business logic; sub-packages for cohesive clusters
                     # (ems: service/payment/, service/seeder/)
src/main/resources/
├── application.yaml         # only bootstrap: name + config-server import
└── messages.properties      # every Message enum code must exist here
```

Notable: **no mapper XML files anywhere** — all MyBatis SQL is Java text blocks in `@Select` annotations. **No migration tool** (Liquibase/Flyway); schema comes from `ddl-auto: update` plus hand-run SQL (`AuditLog.sql`) — see §35 for the risk.

### 4.2 Recommended microservice structure (template)

```text
platform/
├── pom.xml                        # parent: dependency + plugin management
├── shared-library/                # §5 — everything generic
├── config-server/                 #   + configs/<service>.yaml per service (no secrets: env vars)
├── eureka-server/
├── gateway/
├── <feature>-service/             # structure from §4.1
├── database/                      # ALL hand-managed SQL, version controlled:
│   ├── AuditLog_Improved.sql      #   triggers/functions (§16)
│   ├── event_search_view.sql      #   views, extensions
│   └── migrations/                #   numbered migration scripts (or Flyway)
├── docs/
├── docker-compose.infra.yml       # postgres, redis, rabbitmq, minio, eureka
└── docker-compose.yml             # the services
```

### 4.3 Recommended modular-monolith structure

```text
app/
├── pom.xml
└── src/main/java/com/<org>/app/
    ├── common/                    # = shared-library, same packages:
    │   ├── base/ config/ constants/ dto/ enums/ exception/ messaging/ utils/
    ├── feature/
    │   ├── account/               # = auth-service content: controller/ service/ dto/ entity/ repo/ mapper/ enums/
    │   ├── catalog/               # each feature module mirrors §4.1 internally
    │   ├── ordering/
    │   └── reporting/
    └── Application.java
src/main/resources/
├── application.yaml + application-<profile>.yaml   # replaces config-server
└── messages.properties
database/                          # unchanged from microservice layout
```

Rules that keep a monolith modular (and extraction-ready):

- A feature package may import `common.*` and its **own** package — never another feature's `entity`/`repo`. Cross-feature calls go through the other feature's **service interface** (the future API boundary).
- Each feature owns its tables (same ownership rule as §2.2).
- Replace RabbitMQ events with Spring `ApplicationEventPublisher` using the same event DTOs — swapping back to a broker later is then mechanical.

---

## 5. Generic and Centralized Design

The single most important property of this codebase: **one shared library concentrates every cross-cutting concern.** Inventory, with evidence and what each piece prevents:

| Centralized piece | File (shared-library `.../shared_library/`) | Duplication it prevents |
|---|---|---|
| Response envelope | `dto/res/GlobalApiRes.java` (`success`, `message`, `responseCode`, `data`) | per-endpoint response shapes |
| Request envelope | `dto/req/GlobalApiReq.java` (`@NotNull @Valid T data`) | inconsistent body wrapping; cascades validation |
| Success/error builders | `base/controller/BaseController.java` | hand-built envelopes in controllers |
| Pagination request | `dto/req/PaginationRequest.java` (page/size → MyBatis `Page<T>`, JPA `Pageable`, offset/limit) | three pagination dialects per service |
| Search + date filter | `dto/req/SearchFilter.java` extends `PaginationRequest` extends `DateRangeFilter` | one-off filter DTOs |
| ID-only request | `dto/req/IDRequest.java` | one-off `{id}` body classes |
| Paginated response | `dto/res/PaginatedRes.java` + `utils/handler/PaginatedResHandler.java` (adapts both Spring `Page` and MyBatis `IPage`) | mapping boilerplate |
| Dropdown item | `dto/res/DropdownRes.java` (`id`, `name`) | per-entity "option" DTOs |
| Base entities | `base/entity/AuditEntity.java`, `AuditActiveEntity.java` | audit columns re-declared per table |
| Soft-delete repository | `base/repository/GenericRepo.java` | `is_active` filtering re-written per query |
| Entity lookup | `utils/EntityLookupUtil.java` (§6) | find-or-throw boilerplate |
| Exceptions + handler | `exception/*.java`, `exception/CustomExceptionHandler.java` | per-service error mapping |
| Message resolution | `config/CustomMessageSource.java` + `enums/Message.java` + per-service `messages.properties` | hardcoded strings |
| Security | `config/security/SecurityConfig.java`, `PublicSecurityConfig.java`, `jwt/JwtService.java`, `jwt/JwtAuthFilter.java`, `AuthEntryPoint.java`, `CorsConfig.java` | per-service security drift |
| Request identity | `config/auditing/AuthenticatedUser.java` (request-scoped) + `interceptor/AuthInterceptor.java` | JWT parsing in services |
| JPA auditing | `config/auditing/AuditorsInfo.java` | manual created_by stamping |
| Structured logging | `utils/common/LOG.java` (`[URN_x] class:method() MESSAGE ... DATA`) | free-form log formats |
| Null-aware copying | `utils/common/NullAwareBeanUtils.java` | field-by-field update mapping |
| Enum validation | `utils/annotation/ValidEnum.java` + `impl/EnumValidator.java` | manual enum parsing |
| Messaging | `config/rabbitmq/RabbitMQConfig.java`, `messaging/NotificationPublisher.java`, `dto/event/NotificationEvent.java`, `enums/notification/*` | ad-hoc broker wiring |
| HTTP client | `config/WebClientConfig.java`, `utils/web_client/MonoWebClient.java` | per-service WebClient setup |
| MyBatis pagination | `config/MyBatisConfig.java` (`PaginationInnerInterceptor(DbType.POSTGRE_SQL)`) | manual LIMIT/OFFSET math |
| Constants | `constants/GlobalApiConstants.java` (`/api/v1`, `Generic.FETCH_BY_ID/PAGE/DROPDOWN/TOGGLE/...`), `GlobalAppConstants.java` (headers, whitelists) | magic strings |
| Excel export | `utils/ExcelUtil.java` | report-export boilerplate |

**What stays feature-specific (correctly):** business rules and state machines (`EventService.validateDates`, `assertNotTerminal`), ownership checks (`assertOwnership`), domain SQL (each service's `mapper/`), domain enums, payment-gateway integrations (`ems/service/payment/`), seeders.

### Generic but Not Over-Engineered

The codebase demonstrates a healthy altitude, worth codifying:

- **Generalize the third occurrence, not the first.** `MasterDataService` (`ems/.../service/MasterDataService.java`) created `MasterDataEntity` + `MasterDataRepo<T>` + `saveGeneric/toggleGeneric/listGeneric` only because **five** entities (event types, categories, venue types, seat types, ticket categories) share the exact same shape. `Currency`, whose shape differs (code/symbol/default flag), gets its own methods in the same service instead of forcing the abstraction. ✅ This is the model to imitate.
- **Generic helpers take suppliers and functions, not reflection.** `saveGeneric(repo, EventType::new, req, "Event type")` and `getByIdGeneric(..., MasterDataMapper::toRes)` keep type safety and debuggability. 💡 Prefer `Supplier<T>` / `Function<T,R>` parameters over annotation scanning or reflective copying when writing new generic helpers.
- **Reuse the shared request DTOs before writing new ones.** Master-data listing takes plain `SearchFilter`; user dropdown takes a small `UserDropdownFilterReq` only because it genuinely adds a field. 💡 New endpoint inputs must first try `SearchFilter` / `PaginationRequest` / `IDRequest` / `DateRangeFilter`; create a new class only for real extra fields — and make it `extends SearchFilter` rather than re-declaring page/size/search.
- **Know when to stop.** Things intentionally *not* made generic: event workflow transitions, booking money math, payment verification. They would each need per-type hooks that destroy readability. If a "generic" helper needs more than ~2 lambdas or any `instanceof`, split it back into explicit code.
- ⚠️ Anti-example to avoid repeating: `NullAwareBeanUtils.isNullOrEmpty` treats `Integer 0`, `Double 0.0`, and `""` as "absent" — over-generic emptiness that makes it impossible to intentionally set a numeric field to zero through the copy (see §19).

---

## 6. EntityLookupUtil

`shared-library/src/main/java/com/uniora/shared_library/utils/EntityLookupUtil.java`. All methods are `static`, generic over `T extends AuditEntity`, and require a repository extending `GenericRepo<T, Long>` — which is what makes every lookup **soft-delete aware** (`findById` only sees `is_active = true` rows; see §11.2). Messages resolve through `CustomMessageSource` with the `not.found = {0} not found.` template.

🔧 **Refactored during this review:** all lookups are now null-id-safe (previously `findByIdOrNull(repo, null)` and `findByIdOrThrow(repo, null, ...)` threw a raw Spring `InvalidDataAccessApiUsageException` from `repository.findById(null)` instead of behaving per their names), and `findByIdOrNew` gained an explicit-entity-name overload. Contract javadoc added to every method.

### 6.1 Method catalogue (complete, as implemented)

#### `findByIdOrThrow(GenericRepo<T, Long> repository, Long id, String entityName) → T`
- **Purpose:** mandatory active-row lookup; the default read used across all services.
- **Null id / missing / soft-deleted row:** throws `ResourceNotFoundException` → HTTP 404, message `"{entityName} not found."`.
- **`entityName` must be the bare label** (`"Event"`, `"Currency"`). ⚠️ Passing `"User not found"` produced *"User not found not found."* (was live in `auth-service/.../service/AdminUserService.java`; 🔧 fixed — six occurrences).
- Example (`ems/.../service/EventService.java`): `Event event = EntityLookupUtil.findByIdOrThrow(eventRepository, id, "Event");`
- **When not to use:** when you need the row even if toggled off (use `findInactiveByIdOrThrow`), or when absence is normal (use `findByIdOrNull`).

#### `findByIdOrNew(GenericRepo<T, Long> repository, Long id, Supplier<T> supplier) → T`
#### `findByIdOrNew(repository, id, supplier, String entityName) → T` *(🔧 new overload)*
- **Purpose:** the save-or-update entry point (§7). One branch point, centralized.
- **`id == null`** → returns `supplier.get()` — a fresh transient entity (**create**).
- **`id` present and an active row exists** → returns the managed entity (**update**).
- **`id` present but no active row** → throws `ResourceNotFoundException` (invalid/stale/soft-deleted id can never silently create a duplicate).
- The 3-arg form derives the error label from the entity class name via `StringUtils.toTitleSpaced` (e.g. `EventType` → *"Event Type not found."*); the 4-arg form takes the label explicitly. 💡 Prefer the 4-arg form.
- **Transactions:** call inside the same `@Transactional` method that saves; the update branch returns a managed instance, so mutations flush on commit.
- **Soft-deleted rows:** the update branch cannot resurrect them (they 404). Where editing inactive rows *is* the requirement (admin toggles), services deliberately use `findInactiveByIdOrThrow` instead — that exact choice appears in `MasterDataService.saveGeneric`.
- **Incorrect usage:** treating the 404 as "so create one" in the caller — that turns a stale id into a duplicate row; if the client didn't intend an update it must send `id: null`.

#### `findInactiveByIdOrThrow(repository, id, entityName) → T`
- Same as `findByIdOrThrow` but uses `GenericRepo.findInActiveById` (no `is_active` filter) — reaches soft-deleted/toggled-off rows. Used by every toggle endpoint and by master-data editing (`MasterDataService.toggleGeneric`, `TicketTypeService:102`).

#### `findByIdOrNull(repository, id) → T | null`
- Optional lookup: returns `null` for null id (🔧 now), missing row, or soft-deleted row. Never throws. For "attach if present" relations. Prefer `findByIdOrThrow` when the FK is mandatory — don't null-check manually.

#### `existsByIdOrThrow(repository, id, entityName) → void`
- Existence guard without loading the row (`GenericRepo.check(id)` runs `select exists(... and is_active = true)`). Used to validate parent references cheaply: `EntityLookupUtil.existsByIdOrThrow(eventRepository, eventId, "Event")` (`EventFaqService:66`, `EventScheduleService:68`, `TicketTypeService:110`).
- **When not to use:** when you need the entity's fields right after — that's two queries; use `findByIdOrThrow`.

#### `deleteById(repository, id, entityName) → Boolean`
- Lookup-then-**soft**-delete (`GenericRepo.deleteById` is overridden to `set is_active = false`, §11.2). Throws 404 if no active row. Returns `true` (historical signature). Hard removal requires the explicit `repository.deletePermanentlyById(id)`.

### 6.2 Known design notes (kept deliberately, documented)

- ⚠️ The message source is a **static field injected through the instance constructor** — an unusual but working pattern (Spring instantiates the `@Component` once at startup; also used by `LOG`). Kept because changing it would ripple through every call site in five services. 💡 In a brand-new project, prefer instance methods on an injected bean, or a `@PostConstruct` static holder, and keep the same method names.
- Bulk lookups: none exist beyond `GenericRepo.findAllById` (active-only). 💡 If a bulk "find or throw on any missing" is ever needed, add it here — not in a service.

---

## 7. Save and Update with findByIdOrNew

### 7.1 The pattern

One `POST` endpoint; the request DTO carries an optional `id`; the service branches once. **This is the preferred project pattern.** Evidence of the intended flow: `EventService.saveEvent` and `MasterDataService.saveGeneric` both implement exactly this branch — ⚠️ but hand-rolled, because `findByIdOrNew` existed **unused** in the utility. 💡 Future standard: the branch goes through `findByIdOrNew` unless the create path needs extra privileges/setup *before* the lookup decision (as `EventService` does with `assertCanCreateEvents()`).

The complete, project-aligned template (matching real dependencies and style):

```java
@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemRepository itemRepository;          // extends GenericRepo<Item, Long>
    private final NullAwareBeanUtils nullAwareBeanUtils;
    private final AuthenticatedUser authenticatedUser;
    private final String className = this.getClass().getName();

    @Transactional
    public Long saveItem(ItemReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Item item = EntityLookupUtil.findByIdOrNew(itemRepository, req.getId(), Item::new, "Item");

        if (req.getId() == null) {
            item.setOwnerId(authenticatedUser.getId());
            item.setStatus(ItemStatus.DRAFT);
        }
        nullAwareBeanUtils.copyNonNullProperties(req, item);
        return itemRepository.save(item).getId();
    }
}
```

### 7.2 Every step, confirmed against the real code

| Concern | How the project does it | Evidence |
|---|---|---|
| Request id | Optional `Long id` on the save DTO; `null` = create | `EventReq` used by `EventService.saveEvent` |
| Duplicate check w/ update exclusion | Look up by natural key; conflict only if the found row's id differs from `req.getId()` | `MasterDataService.saveGeneric` lines 272-286 |
| Immutable / system fields | Set only in the create branch; **absent from the request DTO** so the copy can't touch them (`status`, `slug`, `organizerId`, counters) | comment + code, `EventService.saveEvent` |
| Related lookups | `existsByIdOrThrow` (guard) or `findByIdOrThrow` (need the row) before the branch | `EventService.saveEvent` lines 84-89 |
| Mapping | `NullAwareBeanUtils.copyNonNullProperties(req, entity)` | everywhere; see caveat §19-R1 |
| Null-field handling | null (and `""`/`0` — ⚠️ §19-R1) request fields are skipped, so updates are partial-friendly | `NullAwareBeanUtils.getNullPropertyNames` |
| Audit fields | Never set manually; `@CreatedBy/@LastModifiedBy` via `AuditorsInfo` | `AuditEntity`, `AuditorsInfo` |
| Transaction | `@Transactional` (jakarta) on the service method | `EventService.saveEvent` |
| Response | Return the id (`Long`); controller wraps with `Message.SAVE` → *"{X} saved successfully."* (create+update both; ⚠️ no distinct "updated" message today — acceptable; use `Message.UPDATE` if the UX needs it) | `EventController.saveEvent` |
| HTTP method | `POST` — body present ⇒ POST, per project rule | `EventController` `@PostMapping` |

### 7.3 When to use separate create and update APIs instead

- The two operations need **different required fields** (create requires what update must not change — e.g. registration `username`).
- Different **authorization** (customers create, only admins update).
- Update is a **workflow action**, not an edit — model it as its own verb endpoint (`/{id}/publish`, `/{id}/cancel` — as `EventController` does).
- State-machine guards make the combined method read as two interleaved methods anyway.

`AuthService.register` vs. admin user edits is the in-repo example of justified separation.

---

## 8. API Design

### 8.1 Controller anatomy (the invariant pattern)

Every controller in all five services follows this exact shape (`auth-service/.../controller/AuthController.java`, `ems/.../controller/EventController.java`, 30+ controllers confirmed):

```java
@RestController
@RequiredArgsConstructor
@RequestMapping(ApiConstants.Item.ITEMS_URL)          // constants, never string literals
public class ItemController extends BaseController {

    private final ItemService itemService;

    @PostMapping                                       // save OR update (id in body)
    public ResponseEntity<GlobalApiRes<?>> saveItem(
            @Valid @RequestBody GlobalApiReq<ItemReq> req,
            @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(
                successResponse(itemService.saveItem(req.getData(), urn), Message.SAVE, "Item"));
    }
}
```

Rules, all confirmed in code:

- URL segments come from `ApiConstants extends GlobalApiConstants`; shared verbs from `Generic` (`FETCH_BY_ID`, `PAGE`, `DROPDOWN`, `TOGGLE`, `DELETE`). Versioning is in the base path: `API_VERSION = "/api/v1"`.
- Resource naming: plural nouns (`/events`, `/venues`, `/bookings`); workflow verbs as sub-paths (`/{id}/publish`, `/{id}/cancel`); admin variants under `/admin/...`; public under whitelisted paths (`/events/search`, `/{id}/public`).
- Body wrapped in `GlobalApiReq<T>` with `@Valid` (cascades into the DTO). Exception on purpose: `logout` takes a raw `LogoutReq`.
- Every endpoint takes the `URN` header and passes it to the service (traceability).
- Controllers **never** contain business logic — verified: all 26 ems controllers are pure delegation. Keep it that way.
- Return `GlobalApiRes<?>` (wildcard) except where the FE benefits from a typed generic (`AuthController.login` returns `GlobalApiRes<AuthRes>`).

### 8.2 HTTP-method policy (project rule — write new code this way)

💡 **The standard:**

1. **Anything with a request body is `@PostMapping`.** List/search/filter endpoints are `POST` with the filter in the body (also avoids GET-body issues in browsers) — e.g. `POST /admin/users` with `GlobalApiReq<SearchFilter>`, `POST /admin/audit-logs/page` with `GlobalApiReq<AuditLogFilterReq>`.
2. **One input kind per endpoint.** Body-taking endpoints take *only* a body (+ headers). Id-only actions take *only* a path variable (`GET /users/{id}`, `POST /events/{id}/publish` with empty body). Never body + path variable + params mixed.
3. `GET` only for id/path-addressed reads with no body. `PATCH`/`DELETE` appear in older controllers (`AdminController` toggle-status, delete) — acceptable legacy; new code may use `POST .../{id}/toggle` and `POST .../{id}/delete` (constants already exist in `GlobalApiConstants.Generic`).

⚠️ Existing deviations to *not* copy (kept for FE compatibility): `AuthController.verifyEmail` uses `@RequestParam token`; nested controllers (`TicketTypeController` et al.) combine `{eventId}` path + body; `NotificationTemplateService.updateTemplate(Long id, NotificationTemplateReq req)` is a body+path update. When such a resource is redesigned, fold the parent id into the request DTO (one `IdName`-style field) and go body-only.

### 8.3 Reusable endpoint templates

```java
// Get by id
@GetMapping(ApiConstants.Item.BY_ID)     // "/{id}"
public ResponseEntity<GlobalApiRes<?>> getItem(@PathVariable Long id,
        @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
    return ResponseEntity.ok(successResponse(itemService.getItemById(id, urn), Message.SUCCESS, "Item fetched"));
}

// Paginated list + search + filters (POST, body-only)
@PostMapping(GlobalApiConstants.Generic.PAGE)    // "/page"
public ResponseEntity<GlobalApiRes<?>> listItems(@Valid @RequestBody GlobalApiReq<SearchFilter> req,
        @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
    return ResponseEntity.ok(successResponse(itemService.listItems(req.getData(), urn), Message.SUCCESS, "Items fetched"));
}

// Dropdown
@PostMapping(GlobalApiConstants.Generic.DROPDOWN)
public ResponseEntity<GlobalApiRes<?>> dropdown(@Valid @RequestBody GlobalApiReq<SearchFilter> req,
        @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
    return ResponseEntity.ok(successResponse(itemService.getDropdown(req.getData(), urn), Message.SUCCESS, "Items fetched"));
}

// Toggle active status (path-only action)
@PostMapping(GlobalApiConstants.Generic.TOGGLE)  // "/{id}/toggle"
public ResponseEntity<GlobalApiRes<?>> toggle(@PathVariable Long id,
        @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
    return ResponseEntity.ok(successResponse(itemService.toggleItem(id, urn), Message.UPDATE, "Item status"));
}

// Soft delete (path-only action)
@PostMapping(GlobalApiConstants.Generic.DELETE)  // "/{id}/delete"
public ResponseEntity<GlobalApiRes<?>> delete(@PathVariable Long id,
        @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
    return ResponseEntity.ok(successResponse(itemService.deleteItem(id, urn), Message.DELETED, "Item"));
}

// Bulk action (body-only; reuse a generic ids DTO — do not create BulkItemDeleteReq)
@PostMapping("/bulk-delete")
public ResponseEntity<GlobalApiRes<?>> bulkDelete(@Valid @RequestBody GlobalApiReq<BulkIdsReq> req,
        @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) { ... }

// File upload (multipart is its own input kind; object-storage-service pattern)
@PostMapping(value = ApiConstants.UPLOAD, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
public ResponseEntity<GlobalApiRes<?>> upload(@ModelAttribute FileUploadReq req) { ... }
```

Status codes: success is always HTTP 200 with `success=true`; errors map by exception type (§21). Pagination/filter/search always ride `SearchFilter`-family DTOs (§9).

---

## 9. Request and Response DTOs

### 9.1 Conventions (confirmed across ~120 DTOs)

| Aspect | Convention | Evidence |
|---|---|---|
| Naming | Requests `XxxReq`, filters `XxxFilterReq`, responses `XxxRes`, list rows `XxxListRes` / report rows `XxxRow` | `dto/req/EventReq`, `MyEventsFilterReq`, `dto/res/EventRes`, `EventListRes`, `BookingReportRow` |
| Request Lombok | `@Getter @Setter` (+validation) | all `dto/req` |
| Response Lombok | `@Getter @Setter @Builder @AllArgsConstructor @NoArgsConstructor` | all `dto/res` |
| Save DTO | optional `Long id` + business fields; **no** audit/system fields | `EventReq` |
| Filter DTO | `extends SearchFilter` (adds only real extra fields, e.g. `status`) | `MyEventsFilterReq`, `OrganizersFilterReq` |
| Validation | Bean Validation on requests: `@NotBlank`, `@Email`, `@Min`, `@ValidEnum(enumClass = ...)` | `RegisterReq`, shared `ValidEnum` |
| Enums over wire | strings validated by `@ValidEnum`, or DB `CASE` → label in list SQL | `UserMapper` status CASE |
| Dates | `LocalDate`/`LocalTime`/`LocalDateTime` (ISO by Jackson); `DateRangeFilter.getToDate()` returns `toDate + 1 day` so BETWEEN filters are inclusive | `DateRangeFilter` |
| Raw JSON passthrough | `@JsonRawValue` on pre-serialized JSONB columns | `AuditLogRes.rowData` |
| Pagination metadata | always `PaginatedRes<T>` `{content, page, size, totalPages, totalElements}` | everywhere |

### 9.2 Entities stay internal

✅ Nothing returns a JPA entity today: list/search endpoints return DTOs straight from MyBatis SQL aliases; detail endpoints either query into a DTO (`EventMapper.findDetailById → EventRes`) or map manually (`MasterDataMapper.toRes`). `User.password` is additionally `@JsonIgnore` as a belt-and-braces guard.

💡 Keep the rule absolute: **an entity never crosses the controller boundary.** It couples the wire format to the schema, leaks columns added later (the audit trigger stores full rows — a leaked entity means a leaked column *twice*), and breaks lazy loading. If a mapper method needs 6+ builder lines, that's still cheaper than one leak.

---

## 10. Generic DTOs and Entities

### 10.1 The shared DTO set (use these before creating anything)

```text
GlobalApiReq<T>      { data }                             — request envelope, @NotNull @Valid
GlobalApiRes<T>      { success, message, responseCode, data }
PaginatedRes<T>      { content, page, size, totalPages, totalElements }
PaginationRequest    { page (1-based from client), size, +getPagination() → MyBatis Page,
                       +getPageable() → Spring Pageable, +getOffset()/getLimit() }
DateRangeFilter      { fromDate, toDate (getToDate() = +1 day) }
SearchFilter         extends PaginationRequest { searchValue (null → "") }
IDRequest            { id }
DropdownRes          { id, name }
AuthenticatedDetail  { id, userType, username, email, fullName, role, scopes, accessToken }
NotificationEvent    { userId | recipientEmail+Name, templateName, channels, variables, custom bodies }
```

⚠️ Quirks to know (kept as-is; they are load-bearing):

- `PaginationRequest.page` is 1-based for clients; `getPage()` converts to 0-based for JPA while `getPagination()` feeds the raw 1-based value to MyBatis-Plus. Don't "fix" one side without the other.
- `SearchFilter.getSearchValue()` never returns null — SQL relies on `#{searchValue} = '' or ...`.
- 💡 Missing but worth adding when first needed (three-strikes rule): `BulkIdsReq { List<Long> ids }`, `KeyValueRes`, `StatusChangeReq { id, status }`. Add them to shared `dto/`, not in a service.

### 10.2 Entity base classes

```java
// AuditEntity (MappedSuperclass, AuditingEntityListener)
createdDate  LocalDateTime  @CreatedDate      (updatable = false)
createdBy    Long           @CreatedBy        (updatable = false)
modifiedDate LocalDateTime  @LastModifiedDate
modifiedBy   Long           @LastModifiedBy

// AuditActiveEntity extends AuditEntity
isActive     boolean        default true      ("is_active")
```

Concrete entity pattern (`auth-service/.../entity/User.java`, `ems/.../entity/Event.java`, 27 ems entities):

```java
@Getter @Setter @Builder @Entity
@Table(name = "items", uniqueConstraints = @UniqueConstraint(columnNames = {"owner_id", "name"}))
@AllArgsConstructor @NoArgsConstructor
public class Item extends AuditActiveEntity {
    @Id
    @SequenceGenerator(name = "item_seq_gen", sequenceName = "item_seq", allocationSize = 1)
    @GeneratedValue(generator = "item_seq_gen", strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ItemStatus status;

    @Column(name = "cover_image_id")     // cross-service reference = plain Long id
    private Long coverImageId;
}
```

Rules confirmed in code:

- **Numeric sequence ids** (`@SequenceGenerator`, `allocationSize = 1`), not UUIDs. Public lookups get a separate `slug` where needed (`Event.slug`).
- Which base to extend: `AuditActiveEntity` for anything soft-deletable/toggleable (23 of 27 ems entities); plain `AuditEntity` for append-only or junction rows (`EventTag`, `StaffActivityLog`) — **and then the repository extends `JpaRepository`, not `GenericRepo`** (whose JPQL references `isActive`). This pairing rule is the actual convention: 23 repos extend `GenericRepo`, 5 extend `JpaRepository`.
- Cross-service references are **plain `Long` columns** (`profileImageId`, `verificationDocumentId` → object-storage's `stored_object.id`) — no cross-service JPA relations. Within a service both styles exist; the dominant, recommended one is id-columns + SQL joins in MyBatis (only `UserRole` uses `@ManyToOne`).
- No `equals`/`hashCode` overrides — entities are compared by id via lookups; Lombok's `@EqualsAndHashCode` is *not* used on entities (correct: avoids proxy pitfalls).
- System-controlled fields (status, counters, owner, audit columns) are never present on request DTOs — the client cannot set them by construction.
- Multi-tenancy: not present; `organizerId` scoping is the app-level analogue. Add a `tenantId` column to the base entity only if the product actually needs it.

---

## 11. Persistence Strategy

### 11.1 The hybrid, as practiced

**JPA/Hibernate** for entity CRUD and simple derived queries; **MyBatis-Plus** (annotation SQL, no XML) for anything that returns DTOs, lists, joins, or aggregates; **DB triggers** for row auditing; **`ddl-auto: update`** for schema evolution (⚠️ see §35).

### 11.2 GenericRepo — centralized soft delete

`shared-library/.../base/repository/GenericRepo.java` overrides the standard Spring Data methods with `#{#entityName}` JPQL so that *every* repository extending it gets, for free:

- `findById` / `findAll` / `findAllById` / `check(id)` — **active rows only**
- `findInActiveById` / `findAllNonActiveAndActive` — escape hatches
- `deleteById` / `delete` / `deleteAll` — **soft delete** (`set is_active = false`)
- `activeById` — reactivation
- `deletePermanentlyById` / `deleteAllPermanently` — explicit hard delete

This is the single reason services almost never mention `is_active` in Java. MyBatis SQL must add `where ... is_active = true` itself (and does — `EventMapper.getMyEvents`).

### 11.3 Decision table (confirmed & recommended)

| Requirement | Approach | Evidence |
|---|---|---|
| Entity save / update | JPA `repository.save()` after `findByIdOrNew` | `MasterDataService.saveGeneric` |
| Lookup / existence / soft delete | `EntityLookupUtil` + `GenericRepo` | everywhere |
| Simple derived query | Spring Data method names | `EventTagRepository.findByEventId` |
| Small dynamic filter on one table | JPA `Specification` | `MasterDataService.nameSpec` |
| Lists/search with joins, optional filters, pagination | MyBatis `@Select` + `Page<T>` | `EventMapper.getMyEvents`, `UserMapper.getAllUsers` |
| Full-text/fuzzy search | MyBatis over a DB view (tsvector + pg_trgm) | `EventMapper.searchByKeyword` + `database/event_search_view.sql` |
| Reports / aggregations | MyBatis `@Select` with `FILTER`/`GROUP BY` | `reporting-service/.../ReportMapper.java` |
| Bulk delete-then-reinsert of children | `@Modifying @Query` bulk JPQL (flushes before inserts) | 🔧 `EventTagRepository.deleteByEventId` |
| Very large fixed multi-step DB workflow | Stored procedure (§14) — none needed yet | — |
| Row-level audit | DB triggers (§16) | `AuditLog.sql` |
| Business-action audit / notifications | Application service + RabbitMQ event | `EventService.cancelEvent` |
| Flexible pagination | MyBatis `Page<T>` via `PaginationInnerInterceptor` | `MyBatisConfig` |

---

## 12. MyBatis and Raw SQL

Every mapper is an interface annotated `@Mapper` with Java-text-block SQL in `@Select`. **There are no XML mapper files** — for this codebase size that is a feature: SQL sits next to its signature. If a single query outgrows ~80 lines or needs `<foreach>`-style dynamism, that specific mapper may move to XML; don't move everything.

### 12.1 The idioms (all from real queries)

```java
@Mapper
public interface ItemMapper {

    @Select("""
        select i.id            as id,
               i.name          as name,
               c.name          as categoryName,             -- alias == DTO field name
               CASE WHEN i.status = 1 THEN 'ACTIVE'
                    WHEN i.status = 0 THEN 'INACTIVE'
                    ELSE 'DELETED' END as status,           -- enum/label mapping in SQL
               i.created_date  as createdDate
        from items i
        left join master_categories c on c.id = i.category_id
        where i.is_active = true                            -- soft-delete filter, always
          and i.owner_id = #{ownerId}                       -- access control IN the query
          and (#{searchValue} = '' or i.name ilike concat('%', #{searchValue}, '%'))
          and (#{status}::text is null or i.status = #{status})        -- optional filter
          and (#{fromDate}::date is null or i.created_date >= #{fromDate})
        order by
          case when #{sortBy} = 'NAME'       then i.name end asc,      -- whitelisted sort
          case when #{sortBy} = 'POPULARITY' then i.view_count end desc,
          i.created_date desc
    """)
    Page<ItemListRes> getItems(@Param("ownerId") Long ownerId,
                               @Param("searchValue") String searchValue,
                               @Param("status") String status,
                               @Param("fromDate") LocalDate fromDate,
                               @Param("sortBy") String sortBy,
                               Page<ItemListRes> page);
}
```

Idiom-by-idiom, with source evidence:

| Idiom | Rule | Evidence |
|---|---|---|
| Parameters | **Always `#{}`** (prepared statements). ✅ Verified: not a single `${}` exists in any mapper — no SQL-injection surface | all 10 mappers |
| Optional filter | `(#{p}::type is null or col = #{p})` — the `::text/::bigint/::date/::boolean/::numeric` cast keeps PostgreSQL happy with null params | `EventMapper.search` |
| Optional search | `(#{searchValue} = '' or col ilike concat('%', #{searchValue}, '%'))` (`SearchFilter` guarantees non-null) | `UserMapper.getAllUsers` |
| Dynamic sort | **Whitelist via `CASE` in `ORDER BY`** — never interpolate a column name | `EventMapper.search` `sortBy` |
| Pagination | Pass `Page<T>` (from `req.getPagination()`) as a parameter; the MyBatis-Plus interceptor rewrites the SQL; convert with `PaginatedResHandler.getPaginatedData(page)` | every list query |
| Result mapping | Column aliases match DTO fields exactly; DTOs returned directly, never entities | all mappers |
| Latest-per-group | `select distinct on (a, b) ... order by a, b, ts desc`, wrapped for final ordering | `AuditLogMapper.fetchAuditLogs` |
| Conditional aggregates | `count(*) filter (where ...)`, `coalesce(sum(x) filter (...), 0)` | `ReportMapper.getBookingStats` |
| Full-text + fuzzy | `websearch_to_tsquery` + `similarity(unaccent(...))` over a view, ranked by `ts_rank`/`greatest(similarity...)` | `EventMapper.searchByKeyword` |

### 12.2 Database-level filtering (project principle)

> **Filter data inside the database query whenever reasonably possible.**

How the codebase honors it: every list API's search/status/date/ownership predicate is SQL; pagination is SQL (`LIMIT/OFFSET` injected by the interceptor); aggregates are SQL. Java post-filtering appears only on toy-sized data (sorting six master-data rows in `MasterDataService.getActiveGeneric`; filtering one event's bookings in `EventService.cancelEvent`) — acceptable because row counts are inherently tiny.

💡 Red flags in review: `findAll()` followed by `.stream().filter(...)`; paginating in Java after loading all rows; `count` implemented as `list.size()`; per-row queries in a loop (N+1 — fetch with a join or an `in` clause instead).

### 12.3 Known SQL defects found and fixed

- 🔧 `auth-service/.../mapper/UserMapper.java` — `getAllUsers`/`findById` joined `role r on r.id = ur.id` (junction PK instead of `ur.role_id`), returning wrong/missing roles whenever the ids diverge; also joined historical role rows. Fixed to `on u.id = ur.user_id and ur.is_active = true` + `on r.id = ur.role_id`.
- ⚠️ Left as-is (documented): `getAllUsers` uses case-sensitive `like` while the dropdown uses `ilike` — unify on `ilike` when next touched. The repeated `min(tt.price)` subquery in `EventMapper.search` (3×) would be a `LEFT JOIN LATERAL` in a rewrite; harmless at current scale.

---

## 13. Database-Level Filtering

(Consolidated rules from §12.2 — kept as its own checklist because it is the project's #1 performance principle.)

1. Ownership/access control is a **`where` clause** (`e.organizer_id = #{organizerId}`), not a Java post-check, whenever the query is list-shaped. Single-row loads may check ownership in Java after fetching (`EventService.assertOwnership`) — that's fine and gives better error semantics (403 vs invisible).
2. Soft-delete (`is_active = true`) must appear in every hand-written list query; JPA paths get it free via `GenericRepo`.
3. Pagination always reaches the DB (`Page<T>` param or `Pageable`) — never slice lists in Java.
4. Aggregations (`sum`, `count filter`) belong in SQL; the DTO receives finished numbers (`BookingStatsRow`).
5. If a screen needs N queries' worth of data, prefer one SQL with joins/CTEs (see `searchByKeyword`'s CTE) over N round trips.

---

## 14. Stored Procedures

**Current state:** the project defines **no stored procedures for application queries** — and correctly so. Its complex needs are met by (a) rich single-statement SQL in MyBatis and (b) plpgsql **trigger functions** + helper functions (`audit_table`, `related_history`, `purge_audit_logs`) that manage the audit subsystem — which *is* the appropriate use of database-resident code here.

### 14.1 When to introduce a procedure (decision rules)

Use a stored procedure when a workload is:
- multi-statement and transactional *entirely inside the DB* (e.g. month-end settlement sweeps),
- a heavy aggregation/report with **fixed** filters run repeatedly (plan reuse),
- data-movement (archiving audit partitions, denormalized rollups),
- or must stay identical for multiple callers (service + cron + psql).

Stay with MyBatis SQL when the query needs **dynamic optional filters, flexible pagination, frequent iteration during development, or app-level readability** — i.e. everything the current mappers do. Simple CRUD never justifies a procedure.

### 14.2 Standards for when the first one arrives

- **Naming:** `sp_<domain>_<action>` (`sp_booking_settle_payouts`); keep in `database/procedures/` (version-controlled, `CREATE OR REPLACE`, idempotent) with a numbered migration referencing it.
- **Parameters:** `IN` params typed like the columns; prefer returning a result set (`RETURNS TABLE(...)`) over `OUT` params for MyBatis friendliness.
- **Transactions:** a `FUNCTION` runs inside the caller's transaction (Spring `@Transactional` still owns commit/rollback). A `PROCEDURE` with its own `COMMIT` must **not** be called inside a Spring transaction — document which kind each one is.
- **Error handling:** `RAISE EXCEPTION USING ERRCODE` with a stable code; map in `CustomExceptionHandler` via the SQL state if it must become a clean 4xx.
- **Testing:** a SQL test script per procedure in `database/tests/` (setup → call → assert → rollback), plus one integration test through the MyBatis call.
- **Portability:** accept that plpgsql pins you to PostgreSQL (the project already uses `jsonb`, `distinct on`, `filter`, `tsvector` — that ship has sailed; don't pretend otherwise).

Template (project-aligned):

```sql
-- database/procedures/sp_item_monthly_rollup.sql
CREATE OR REPLACE FUNCTION sp_item_monthly_rollup(p_month DATE)
RETURNS TABLE (category_id BIGINT, total_items BIGINT, total_value NUMERIC) AS $body$
BEGIN
    RETURN QUERY
    SELECT i.category_id,
           count(*),
           coalesce(sum(i.price), 0)
    FROM items i
    WHERE i.is_active = true
      AND date_trunc('month', i.created_date) = date_trunc('month', p_month)
    GROUP BY i.category_id;
END;
$body$ LANGUAGE plpgsql STABLE;
```

```java
@Select("select * from sp_item_monthly_rollup(#{month})")
List<ItemRollupRow> getMonthlyRollup(@Param("month") LocalDate month);
```

---

## 15. Database Triggers

**Current state:** triggers are used for exactly one thing — the audit log (§16) — which is the textbook-correct trigger use case: capturing low-level row changes uniformly, including changes made outside the application. The design (from `AuditLog.sql`):

- One generic row-level function (`if_modified_func`) attached to every table as `audit_trigger_row` — `AFTER INSERT OR UPDATE OR DELETE ... FOR EACH ROW`.
- One statement-level function for `TRUNCATE` (`audit_trigger_stmt`).
- An installer function `audit_table(regclass)` + a `DO` block attaching to all existing tables, **plus an event trigger** (`audit_new_table_trigger` on `ddl_command_end` / `CREATE TABLE`) that auto-attaches to any table Hibernate's `ddl-auto: update` creates later. ✅ This pairing is what keeps trigger coverage complete with zero maintenance.

Rules distilled from this implementation:

| Topic | Standard |
|---|---|
| Appropriate uses | audit history, append-only change capture, derived-record maintenance, guarding invalid DB-level transitions |
| Never in triggers | core business logic, anything calling external services, workflow decisions, frequently-changing product rules, anything an API response depends on synchronously |
| BEFORE vs AFTER | AFTER for logging/history (see `audit_trigger_row`); BEFORE only to mutate/validate `NEW` (see improved `audit_logs_immutable` guard) |
| OLD/NEW | serialize with `to_jsonb(OLD/NEW)`; diff with `jsonb_each` + `IS DISTINCT FROM` (null-safe) |
| Recursion | audit triggers insert into `audit_logs` only, and `audit_logs` itself is excluded from `audit_table` — no cycles. Keep any new trigger's write-set disjoint from its own table |
| Naming | `audit_trigger_row`, `audit_trigger_stmt`; new ones follow `<purpose>_trigger_<row|stmt>` |
| Security | trigger functions are `SECURITY DEFINER SET search_path = pg_catalog, public` — required so app roles can't bypass, and search-path-pinned against hijacking ✅ |
| Performance | row triggers add one INSERT per write — acceptable OLTP cost; keep functions branch-cheap; 🔧 improved version skips no-op UPDATEs entirely |
| Transactions | trigger work commits/rolls back atomically with the triggering statement — an aborted business transaction leaves **no** audit row (correct) |
| Errors | an exception in a trigger aborts the statement — audit failure fails the write (safe-by-default; if the business ever prefers lossy auditing, that's an explicit product decision) |
| Deployment | idempotent scripts (`CREATE OR REPLACE`, `DROP TRIGGER IF EXISTS`) in `database/`, run per environment; never hand-edit only in prod |
| Testing | psql script: insert/update/delete a scratch row, assert `audit_logs` contents, rollback |
| Hidden side effects | keep the *whole* trigger inventory in `database/` — a trigger not in version control is a landmine (the original `AuditLog.sql` at repo root was the only copy; now also normalized under `database/`) |

---

## 16. Audit Logging

Primary source analyzed: **`AuditLog.sql` (repo root)**. Improved version delivered: **`database/AuditLog_Improved.sql`** (original untouched).

### 16.1 What the implementation actually is

**Table `audit_logs`:**

| Column | Meaning | Notes |
|---|---|---|
| `id BIGSERIAL` | PK | |
| `table_name TEXT` | source table | `TG_TABLE_NAME` |
| `reference_id TEXT` | the row's `id`, extracted from the JSONB | text: works for any PK type |
| `rel_id oid` | `TG_RELID` (table OID) | survives table renames |
| `action TEXT` | `INSERT/UPDATE/DELETE/TRUNCATE` (CHECK) | |
| `action_by TEXT` | resolved actor | see resolution below |
| `action_date TIMESTAMPTZ` | `clock_timestamp()` | real time, not txn start |
| `txid BIGINT` | `txid_current()` | groups multi-row changes of one transaction |
| `application_name TEXT` | `current_setting('application_name')` | fed by `?ApplicationName=` in every JDBC URL — identifies **which microservice** wrote the row ✅ |
| `ip_address INET` | `inet_client_addr()` | ⚠️ this is the **service host's** DB-connection address, *not* the end user's IP — the UI must label it accordingly |
| `row_data JSONB` | full OLD row (UPDATE/DELETE) | GIN-indexed |
| `changed_fields JSONB` | UPDATE diff — only keys whose value changed (`IS DISTINCT FROM`) | |
| `new_data JSONB` | full NEW row (INSERT/UPDATE) | |

**Actor resolution — the hybrid that makes this design work:** the application (JPA auditing, `AuditorsInfo`) writes `created_by`/`modified_by` (user id from JWT) into every row; the trigger then reads them back: `action_by := COALESCE(new.modified_by, new.created_by, 'SYSTEM')`. No session variables required on the hot path. The TRUNCATE trigger alone consults `current_setting('audit.app_user_id', true)` — ⚠️ which the application never sets (a dormant hook; wired properly in the improved version).

**Read side:** `auth-service` exposes `POST /api/v1/admin/audit-logs/page` (latest action per `(table_name, reference_id)` via `distinct on`) and `POST .../history` (full timeline for one record) — `AuditLogsController`, `AuditLogMapper`. The `related_history(schema, table, id)` SQL function (FK-walking child-history) exists but is not yet called by the app.

### 16.2 The five audit layers, and which mechanism owns each

| Layer | Owner | Where |
|---|---|---|
| 1. Row-level data audit (what changed) | **DB triggers** | `audit_logs` |
| 2. Application/business audit (why; domain vocabulary) | app services writing domain rows (`StaffActivityLog` entity in ems) | per-feature tables |
| 3. Security events (logins, lockouts, token revocation) | auth-service (`LoginAttemptService`, Redis blacklist) — currently ⚠️ log-only for failures; recommended: a `security_events` table (append-only, same audit-table idioms) | |
| 4. Business activity feed (user-visible history) | app services → notification/in-app | notification-service |
| 5. Operational logs (debugging) | `LOG`/SLF4J → stdout | not a durable audit source; never treat as one |

💡 **Recommended hybrid (the standard):** triggers own layer 1 completely and automatically (they even catch psql hotfixes); the app owns layers 2–4 with vocabulary triggers can't know (endpoint, URN, business action name). The `?ApplicationName` JDBC tag + `created_by/modified_by` columns are the bridge; if end-user IP / URN must reach layer 1, pass them as **transaction-local settings** — `SELECT set_config('audit.urn', ?, true)` at transaction start (the improved SQL reads `audit.app_user_id`, `audit.urn`, `audit.client_ip`; `set_config(..., true)` is transaction-scoped, hence connection-pool-safe). That is the safest context-passing approach for PostgreSQL + HikariCP: no session leakage, no extra round trip on non-audited reads, no schema coupling.

### 16.3 Weaknesses found → improvements delivered (`database/AuditLog_Improved.sql`)

| # | Weakness in original | Improvement |
|---|---|---|
| 1 | `to_jsonb(OLD/NEW)` stores **password hashes / tokens verbatim** (e.g. `users.password`) — readable by every audit-log admin | `audit_redact()` masks any JSON key matching `password|token|secret|otp|credential` in `row_data`/`changed_fields`/`new_data` |
| 2 | No-op UPDATEs (save without changes) still insert a row with empty diff | diff computed first; `IF v_changed IS NULL THEN RETURN NEW` |
| 3 | History query `(table_name, reference_id) ORDER BY action_date DESC` has only single-column indexes | composite `idx_audit_history (table_name, reference_id, action_date DESC)` |
| 4 | End-user context (real IP, URN, acting user for TRUNCATE) unreachable | transaction-local GUCs `audit.app_user_id` / `audit.urn` / `audit.client_ip`, additive nullable columns `urn`, `end_user_ip` (existing mapper queries unaffected) |
| 5 | Nothing prevents `UPDATE/DELETE` on `audit_logs` (only `REVOKE ... FROM PUBLIC`) | `audit_logs_immutable` BEFORE trigger raises on mutation; commented role-grant recipe (`GRANT SELECT, INSERT` only) |
| 6 | No retention story | `purge_audit_logs(interval)` (temporarily lifts the guard inside its own transaction); guidance: partition by month at high volume |

Also codified: masking extends to any new sensitive key by regex; large JSON rows are fine in JSONB but keep the GIN index only on `row_data` unless searches need more; access control = admin-only read API (already the case: audit endpoints sit under `/admin`).

---

## 17. Service Layer

The invariant service shape (all ~40 services follow it):

```java
@Service
@RequiredArgsConstructor                      // constructor injection ONLY — no field injection anywhere ✅
public class ItemService {
    private final ItemRepository itemRepository;      // JPA for writes
    private final ItemMapper itemMapper;              // MyBatis for reads
    private final NullAwareBeanUtils nullAwareBeanUtils;
    private final AuthenticatedUser authenticatedUser;   // request-scoped identity
    private final NotificationPublisher notificationPublisher;
    private final String className = this.getClass().getName();

    @Transactional                                     // jakarta.transaction on WRITE methods
    public Long saveItem(ItemReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);  // first line, always
        // validate → lookup → mutate → save → publish → return id
    }
}
```

Confirmed conventions:

- **No service interfaces** — concrete classes only. ✅ Right-sized: interfaces would add ceremony with a single implementation. Introduce one only when a genuine second implementation exists (payment gateways do exactly this: `PaymentGatewayService` interface with `EsewaPaymentService` / `KhaltiPaymentService` in `ems/service/payment/`).
- Method contract: take `(ReqDto, String urn)` or `(Long id, String urn)`; log first; return DTOs or ids — never entities.
- **Authorization lives here**, explicit and readable: `assertOwnership`, `assertCanCreateEvents`, `assertNotTerminal` (`EventService`) — private `assert*` methods throwing `AccessDeniedException`/`BadRequestException`. 💡 Name all guard methods `assert*` and keep them private per service.
- Orchestration + side effects: mutate → `repository.save` → `notificationPublisher.publish(...)` inside the same method; schedulers (`ems/scheduler/*`) reuse service methods (`BookingService.expireStaleBookings`) rather than duplicating logic. ✅
- Large-method watch: `BookingService.createBooking` (~90 lines) and `AuthService.register` are at the readable limit — split by extracting private steps, not by creating helper services.

---

## 18. Controller Layer

Fully covered in §8.1 — controllers extend `BaseController`, validate, delegate, wrap. ✅ **Verified: no business logic exists in any controller** (all 38 controllers across five services are pure delegation; nothing to refactor). Two structural notes:

- `PaymentCallbackController` is the one legitimate "does something" controller — it translates gateway redirects into a service call and a browser redirect; still no business rules inline. That's the ceiling of controller intelligence.
- 💡 Return `ResponseEntity.ok(successResponse(...))` always; non-200 paths belong to exceptions, never hand-built in controllers.

---

## 19. Mapping

Three mapping mechanisms coexist — each with a defined job (💡 keep this division; do **not** introduce MapStruct/ModelMapper into it):

1. **MyBatis SQL aliasing** (read path): the query *is* the mapper — aliases match DTO fields. Zero Java mapping for lists/reports.
2. **Static manual mappers** (detail responses): `MasterDataMapper.toRes(...)` — a final class, private constructor, static builder-based methods. Explicit, debuggable, refactor-safe.
3. **`NullAwareBeanUtils.copyNonNullProperties(source, target)`** (write path req→entity, and clone flows): copies matching-name/type properties, skipping "empty" source values.

⚠️ **R1 — the sharp edge of #3 (documented, deliberately not changed):** "empty" means `null`, `""`, `Integer 0`, **and** `Double 0.0` (`NullAwareBeanUtils.isNullOrEmpty`). Consequences:
- You cannot set a numeric field to `0` or blank a string through the copy. If a feature needs "clear this field" or "price = 0", set it **explicitly after** the copy (the pattern already used: `MasterDataService.saveGeneric` re-applies `displayOrder` explicitly because of exactly this).
- Changing the semantics now would silently alter every save/update in the platform — the safe evolution is an overload (`copyNonNullProperties(src, target, boolean strictNullOnly)`) adopted per call site.
- The upside is why it exists: **update requests can omit fields freely and never null-out existing data** — the requirement §14 of the brief asks for.

Cloning uses the same utility plus explicit resets of system fields (`EventService.cloneEvent`: `setId(null)`, counters zeroed) — the correct idiom for copy features.

---

## 20. Validation

Layered, from cheap to deep — all layers observed in code:

1. **Envelope:** `GlobalApiReq.data` is `@NotNull @Valid` — a missing body fails before anything else.
2. **Bean Validation on request DTOs:** `@NotBlank`, `@Email`, `@Min`, `@Size`, plus the shared **`@ValidEnum(enumClass = X.class, nullable = true/false)`** for string-to-enum fields (validates single values *and* `List<String>`). Errors are collected by the handler and rendered as `"{Field} is required."` / `"Invalid {Field}."` with title-spaced field names (`CustomExceptionHandler.handle`).
3. **Business-rule validation in services:** date/cross-field logic (`EventService.validateDates` — start≥now+24h on create, end≥start, registration-before-start), state guards (`assertNotTerminal`), quantity/stock checks (`TicketTypeService`).
4. **Duplicate validation:** natural-key lookup with update-exclusion (§7.2) *plus* DB unique constraints as the backstop (`@UniqueConstraint` on entities) — when a race slips through, the `DataIntegrityViolationException` handler still returns a clean 400 with the constraint name.
5. **Related-entity validation:** `existsByIdOrThrow` / `findByIdOrThrow` before use (§6).

💡 Messages: validation codes come from `messages.properties` via the `Message` enum (`required`, `request.invalid`); business rules may throw `BadRequestException("literal sentence")` — the raw-message constructor is the accepted style for one-off rules (dominant in `EventService`), while recurring messages must become codes.

---

## 21. Exception Handling

### 21.1 The hierarchy (shared-library `exception/`)

```text
AppException (RuntimeException; carries Message code OR raw message, +args, +status, +source)
├── BadRequestException            → 400
├── UnauthorizedException          → 401
├── AccessDeniedException          → 403
├── ResourceNotFoundException      → 404
├── ResourceAlreadyExistsException → 409
├── InternalServerException        → 500
└── TypeMismatch                   → 400
ApiException (RuntimeException; for propagating downstream-service errors with their status)
```

Two construction styles per class, both supported: `new ResourceNotFoundException(Message.NOT_FOUND, "Event")` (code+args → localized) and `new BadRequestException("Only draft events can be deleted")` (raw).

### 21.2 The single global handler

`CustomExceptionHandler` (`@RestControllerAdvice`, extends `BaseController`) maps, in order: `AppException` (status from the exception; message resolved from code+args or raw), `ApiException`, `MethodArgumentNotValidException`/`BindException` (field-error aggregation → comma-joined message, 400), `MissingRequestHeaderException` (400), `HttpRequestMethodNotSupportedException` (405), **`DataIntegrityViolationException`** (pattern-switch on the Hibernate cause: unique/FK/not-null via SQLSTATE → `Message.UNIQUE_VIOLATION` etc. with the constraint name; data/length/format violations; JDBC/syntax → 500), and a catch-all `Exception`.

Error body is the same envelope as success — `{ success: false, message, responseCode }` — so clients parse one shape. Example:

```json
{ "success": false, "message": "Event not found.", "responseCode": "404" }
```

🔧 **Refactored:** catch-all now returns **500** (was 400 with an "Internal server error." message — status/message contradiction clients could mis-branch on); the `DataIntegrityViolation` handler no longer NPEs when the exception has no cause; the constructor no longer demands two copies of `CustomMessageSource`.

💡 The error **flow** rule: services throw the shared exceptions (never try/catch-to-500 yourself; never return error-shaped DTOs); controllers stay clean; only integration edges (`AuthServiceClient`, `NotificationConsumer`) catch-and-degrade, and each logs the cause.

---

## 22. Security

### 22.1 What exists (all in shared-library, enabled per service by `security.jwt.enabled`)

- **JWT** (jjwt): separate HMAC keys for access & refresh tokens; claims include `type` (`access` / `refresh` / staff-session types), user id (`jti`), userType, role, fullName. `JwtService` generates/validates/blacklists (Redis, TTL = remaining token life). Refresh flow + logout blacklisting implemented in `auth-service/.../AuthService`.
- **Filter chain** (`SecurityConfig`): stateless, CSRF off, CORS from `app.cors.allowed-origins`, whitelist (`GlobalAppConstants.WHITELISTED_URLS`) `permitAll`, everything else `authenticated`, JSON 401s via `AuthEntryPoint` (typed messages for locked/disabled/expired accounts). `PublicSecurityConfig` registers an explicit permit-all chain when `security.jwt.enabled=false` — without it, Boot's default chain would lock everything (the comment in the file documents this trap ✅).
- **`JwtAuthFilter`:** only `type=access` tokens populate the SecurityContext; blacklisted → 401 JSON; expired → 401. Principal = `AuthenticatedDetail`.
- **`AuthInterceptor` + `AuthenticatedUser`:** per-request identity bean for services + JPA auditing. 🔧 Fixed here: the deviceId check was a boolean tautology that **never rejected anything** (`!(A || !B || !C)` — unsatisfiable); it now actually enforces `MBL_`/`WEB_`/`UNKNOWN_` prefixes. Also removed a `sendError`+`throw` double-response and a pointless Gson→Jackson principal round-trip (now a type-safe `instanceof` pattern match).
- **Authorization model:** ⚠️ the authentication token is built with **no authorities** (`UsernamePasswordAuthenticationToken(detail, null, null)`) — so `@PreAuthorize`/`hasRole` can never match despite `@EnableMethodSecurity`. All real authorization is **explicit service-level checks** on `authenticatedUser.getUserType()` / ownership ids (`EventService.assertCanCreateEvents`). 💡 Either keep that style *consistently* (it is honest and testable), or — better long-term — map `role`/`scopes` claims into `GrantedAuthority`s in `JwtService.getAuthentication` and gate admin controllers with `@PreAuthorize`; today an admin URL is protected only by "is authenticated" + service checks where present (see §35).
- **Non-user actors:** event staff authenticate via OTP-issued session tokens validated by `StaffAuthInterceptor` (ems-local), deliberately kept out of the shared user SecurityContext ✅.
- **Inter-service:** `/api/v1/internal/**` endpoints are whitelisted — trust is network-level (compose network). Gateway routes only `/auth|/event|/document|/notification|/report` prefixes; direct service ports are the exposure to control at deploy time.

### 22.2 Standards

- New public endpoints: add the exact path to `WHITELISTED_URLS` **with a comment** (the file already annotates payment-callback and staff entries this way ✅ — keep that discipline; stale entries are attack surface).
- Passwords: BCrypt only (`PasswordEncoder` bean). Tokens/secrets never logged, never in audit JSON post-`AuditLog_Improved`.
- ⚠️ `WebClientConfig.getClientConfigWithHttps()` uses `InsecureTrustManagerFactory` (trust-all TLS) — acceptable against sandbox gateways only; production external calls must use the default trust store (documented risk, not silently "fixed" because eSewa/Khalti sandbox flows depend on the current bean).

---

## 23. Configuration

- **Spring Cloud Config, native mode:** every service's `application.yaml` holds only `spring.application.name` + `config.import: configserver:` + `fail-fast/retry`; real config lives in `config-server/src/main/resources/configs/<service>.yaml`.
- **Secrets discipline:** values are `${ENV_VAR:dev-default}` placeholders (`${POSTGRES_PASSWORD:...}`, JWT keys, mail credentials). Dev defaults in the repo are a conscious convenience; 💡 production must inject all of them via environment (compose/k8s secrets) — and rotate anything that ever shipped as a default. Never put a prod credential in `configs/*.yaml`.
- **Profiles:** none in use; environment differentiation is entirely env-var-driven. Acceptable; if profiles arrive, keep them in config-server (`<service>-<profile>.yaml`).
- **Conditional shared beans:** infrastructure beans degrade gracefully — `@ConditionalOnProperty("security.jwt.enabled")` (whole security stack), `@ConditionalOnClass(RabbitTemplate.class)` (messaging) — so a service that doesn't use RabbitMQ simply omits the dependency. ✅ Follow this pattern for any new shared infra bean.
- **Config hygiene rule (learned the hard way):** YAML children of one key must share indentation — a two-space drift under `spring:` made config-server return 500 for one service and blocked its startup (fixed this session in `configs/object-storage-service.yaml`). Keep every `configs/*.yaml` `spring:` block uniform; `fail-fast: true` (already set) is what surfaces such errors immediately instead of at first use.
- **Monolith translation:** the whole `configs/` directory collapses into `application.yaml` + profile files; the env-var placeholder discipline is unchanged.

---

## 24. Logging

- **Framework:** SLF4J/Logback (Boot default); gateway has a dedicated `logback-spring.xml`.
- **Structured app logging** via the shared `LOG` utility: `LOG.info(urn, className, AppUtil.getMethodName(), message, data)` → `[URN_<urn>] , <class>:<method>() MESSAGE : <msg> , DATA = <json>`. Every service method's first line logs the request marker (`GlobalAppConstants.REQUEST`). The `data` argument is Gson-serialized — 💡 **never pass DTOs containing credentials** (`AuthReq`); pass `null` and log ids instead (current call sites comply: they pass `null`).
- **Correlation:** two ids on purpose — client-supplied `URN` (per business request, flows into logs and — via the improved audit SQL — into `audit_logs.urn`) and gateway-minted `X-Trace-Id` (per hop, echoed on responses, logged with latency by `RequestTracingFilter`). 💡 Wire `X-Trace-Id`/URN into MDC when log aggregation arrives, so the correlation survives multi-line stack traces.
- **Error logging:** the exception handler logs every mapped exception with stack trace; integration clients log-and-degrade (`AuthServiceClient`). Security logs: JWT failures are `log.debug` in the filter (deliberately quiet), auth entry-point logs at error.
- **Masking:** no automatic log masking exists — the rule is *don't log sensitive payloads at all* (see above), and the audit layer masks at the DB (improved SQL).

---

## 25. Transactions

- **Annotation:** `jakarta.transaction.Transactional` on **write** service methods (`EventService.saveEvent`, `BookingService.createBooking`); read paths are typically un-annotated (MyBatis reads are auto-commit; `GenericRepo` queries carry `@Transactional(readOnly = true)` at the repository level).
- **Boundary = the service method.** Controllers never open transactions; schedulers call transactional service methods (`TicketReservationScheduler → expireStaleBookings`).
- **Rollback:** all shared exceptions are `RuntimeException`s → automatic rollback; and because audit triggers run inside the same transaction, a rolled-back write leaves no audit residue (§15).
- **Multi-entity workflows** stay in one method/one transaction: `cancelEvent` flips the event, releases ticket holds, cancels bookings, then publishes notifications. ⚠️ Note the ordering subtlety: RabbitMQ publish is **not** transactional — a rollback *after* publishing would emit a ghost notification. Current code publishes as the last step, minimizing (not eliminating) the window. 💡 Standard: side-effect publishes go last in the method; if exactly-once ever matters, introduce a transactional-outbox table (the audit-trigger machinery makes that pattern cheap here).
- **Bulk JPQL flush ordering:** delete-then-reinsert children needs `@Modifying @Query` bulk deletes (executed immediately) — the derived `deleteByEventId` variant queued deletes after inserts and tripped the unique constraint (🔧 fixed in `EventTagRepository`; this is the standard for all child-collection rewrites).
- **Cross-service:** no distributed transactions, deliberately. Remote calls (`AuthServiceClient`) are reads; writes-then-events are eventually consistent. Keep it that way — never span a DB transaction over a WebClient call.
- **Procedures/triggers:** see §14/§15 — functions join the caller's transaction.

---

## 26. Microservice Pattern

The checklist a **new service** must satisfy (everything below is what the five existing services actually do):

1. Module registered in the parent `pom.xml`; depends on `shared-library`.
2. `application.yaml` = name + config-server import + fail-fast; full config as `config-server/.../configs/<name>.yaml`; JDBC URL carries `?ApplicationName=${spring.application.name}`.
3. Registers with Eureka; gateway gets a route (`Path=/<prefix>/**`, `StripPrefix=1`).
4. `security.jwt.enabled: true` unless the service is genuinely public; public paths added (commented) to `WHITELISTED_URLS`.
5. Structure per §4.1; controllers per §8; services per §17; persistence per §11.
6. `messages.properties` covering every `Message` code the service uses.
7. Table ownership declared (§2.2): this service is the only writer of its tables.
8. Inter-service **reads** via `MonoWebClient` against the owner's `/internal` endpoints; **side effects** via RabbitMQ events using shared event DTO + template-name enum.
9. Audit: nothing to do — the event trigger auto-attaches to new tables; just keep `created_by/modified_by` flowing (extend the base entities).
10. Docker-compose service entry + healthcheck; no secrets in the image.

Distributed-audit context: `application_name` tells you *which service*; `created_by` tells you *which user* — both come free from following 2 and 9.

---

## 27. Monolith Pattern

Mapping every microservice concept to the modular monolith (§4.3 structure):

| Microservice concept | Monolith equivalent |
|---|---|
| shared-library | `common/` package (same sub-packages, same classes verbatim) |
| config-server | `application.yaml` + profiles; same env-var placeholders |
| gateway routing | just controller base paths (`/api/v1/...`); tracing filter → a servlet `OncePerRequestFilter` |
| Eureka | nothing (in-process calls) |
| `MonoWebClient` clients | direct injection of the other feature's **service interface** |
| RabbitMQ events | `ApplicationEventPublisher` + `@EventListener` (keep the same `NotificationEvent` DTO) |
| Per-service DB ownership | per-feature table ownership (enforced by review + package visibility) |
| Service startup seeders | same `@PostConstruct`/`CommandLineRunner` seeders |
| Audit triggers | identical — the SQL doesn't care how many JVMs write |

Coding standards (§6–§25) apply **unchanged**: same controllers, same `GlobalApiReq/Res`, same `EntityLookupUtil`, same MyBatis idioms, same soft delete, same exception model. That consistency is the point: a feature module can be lifted out into a service later by adding a pom, a config YAML, and replacing its inbound service-interface calls with a client + events.

---

## 28. Naming Conventions

| Thing | Convention | Example |
|---|---|---|
| Packages | lowercase, by layer | `controller`, `dto/req`, `dto/res`, `repo`, `mapper` |
| Controller / Service | `XxxController`, `XxxService`; admin variants `AdminXxx...` | `AdminEventController` |
| Repos | `XxxRepository extends GenericRepo<Xxx, Long>` | `EventRepository` |
| MyBatis mapper | `XxxMapper` (interface, `@Mapper`) | `EventMapper` |
| Manual DTO mapper | `XxxMapper` (final class, static methods) — same suffix, different package role | `MasterDataMapper` |
| DTOs | `XxxReq`, `XxxFilterReq`, `XxxRes`, `XxxListRes`, `XxxRow` | §9.1 |
| Entities | singular noun; tables plural snake_case; master tables `master_*` | `Event` → `events`; `master_event_types` |
| Columns | snake_case; booleans `is_*`; FKs `<entity>_id` | `is_active`, `organizer_id` |
| Sequences | `<entity>_seq` + `<entity>_seq_gen` | `user_seq` |
| Enums | SCREAMING_SNAKE values; status enums `XxxStatus` | `BookingStatus.PENDING_PAYMENT` |
| Message codes | dot.case in `messages.properties`; enum `Message.UPPER_SNAKE` | `not.found` / `NOT_FOUND` |
| API constants | nested static classes per resource in `ApiConstants extends GlobalApiConstants` | `ApiConstants.Event.PUBLISH` |
| URLs | plural resources, kebab-case segments, verbs as `/{id}/<action>` | `/api/v1/events/{id}/publish` |
| Guard methods | `assert*`, private, in the service | `assertOwnership` |
| Triggers / DB functions | `audit_trigger_row`, `if_modified_func`, `sp_*` for procedures | §15/§14 |

---

## 29. Testing

**Honest current state:** ⚠️ test coverage is effectively zero — each service has only the generated `contextLoads` test (e.g. `event-management-service/src/test/java/com/uniora/ems/...`), and even those are placeholders. Nothing else exists: no service tests, no mapper tests, no trigger tests.

💡 **Recommended standard (pragmatic order of value for this architecture):**

1. **Service unit tests** (JUnit 5 + Mockito — already on the classpath via `spring-boot-starter-test`): business rules first — date validation, state guards, duplicate-exclusion, booking math. Mock repos/mappers/`AuthenticatedUser`. Naming: `methodName_condition_expectedOutcome()`.
2. **MyBatis mapper tests** against real PostgreSQL (Testcontainers): each mapper method with filter permutations — this is where the `(#{p}::type is null or ...)` idioms and joins actually break. (The `UserMapper` join bug fixed in §12.3 is precisely the class of defect these catch.)
3. **Trigger/audit tests:** SQL-level (insert/update/delete scratch rows, assert `audit_logs` rows, assert redaction and no-op-update skip) — runnable via Testcontainers in the same suite.
4. **Controller slice tests** (`@WebMvcTest`): envelope + validation messages + exception mapping for one representative controller per service.
5. **One end-to-end happy path per service** (`@SpringBootTest` + Testcontainers postgres/rabbitmq): register→login→create→list.
- Test data: builders on response/entity classes are already everywhere — add small `TestFixtures` per service instead of SQL dumps; keep fixtures minimal per test.

CI gate: `mvn verify` green as merge condition; add coverage later, not first.

---

## 30. Refactoring Performed

Every item below was **actually changed and compiled** (`mvn compile` clean across all modules). No business behavior was intentionally altered except where the old behavior was a defect.

| # | File(s) | Problem | Fix |
|---|---|---|---|
| R1 | `shared-library/.../config/security/interceptor/AuthInterceptor.java` | deviceId validation was a boolean tautology — `!(a.startsWith("MBL_") || !a.startsWith("WEB_") || !a.equals("UNKNOWN_"))` can never be true, so **any** deviceId passed; also `response.sendError(...)` *plus* `throw` produced committed-response conflicts and non-JSON errors; principal was round-tripped Gson→String→Jackson on every request | real prefix check (`MBL_`/`WEB_`/`UNKNOWN_`), single `throw BadRequestException` (rendered as the standard JSON envelope by the advice), `instanceof AuthenticatedDetail` pattern-match instead of double serialization |
| R2 | `shared-library/.../exception/CustomExceptionHandler.java` | catch-all handler returned **400** with an "Internal server error." message; constructor demanded two `CustomMessageSource`s; `DataIntegrityViolationException` with null cause → NPE inside the handler | 500 for unknown exceptions; single-parameter constructor; null-cause guard returning 500 |
| R3 | `shared-library/.../utils/EntityLookupUtil.java` | `findByIdOrNull(repo, null)` / `findByIdOrThrow(repo, null, …)` threw raw `InvalidDataAccessApiUsageException` (500-ish) instead of behaving per their contracts; `findByIdOrNew` unused partly because the error label was uncontrollable | null-id safety on all lookups (null id → 404 or null per contract), added `findByIdOrNew(repo, id, supplier, entityName)` overload, full contract javadoc (§6) |
| R4 | `auth-service/.../mapper/UserMapper.java` | `join role r on r.id = ur.id` joined the role PK to the **junction** PK → wrong/duplicate/missing roles; historical (inactive) role rows also joined | `join user_role ur on u.id = ur.user_id and ur.is_active = true` + `join role r on r.id = ur.role_id` in `getAllUsers` and `findById` |
| R5 | `auth-service/.../service/AdminUserService.java` | `findByIdOrThrow(..., "User not found")` rendered *"User not found not found."* via the `{0} not found.` template (6 call sites) | argument corrected to `"User"` |
| R6 | `shared-library/.../utils/handler/PaginatedResHandler.java` | `new Gson()` constructed **per row** inside stream mapping | single static `GSON` |
| R7 | `shared-library/.../utils/common/AppUtil.java` | internal-call header builder sent `deviceId: <urn>` (a UUID — violating its own device-id convention; latent breakage once R1 made validation real) | sends `WEB_INTERNAL_SERVICE` |
| R8 | `shared-library/.../enums/Message.java` | leftover codes from a previous project (`MULTIPLE_RENT`, `BUSINESS_WON_LOSS_BOTH_TRUE`), unreferenced | removed (compile-verified unused) |
| R9 | deleted `shared-library/.../utils/handler/WebClientResHandler.java`, `.../utils/builder/FormDataBuilder.java` | 100 %-commented-out dead files referencing another project's packages (`com.ch.lalpurja`) | removed |
| R10 | `event-management-service/.../repo/EventTagRepository.java` *(this session, pre-review)* | derived `deleteByEventId` queued deletes after re-inserts in the same flush → unique-constraint violation on every event edit with unchanged tags | `@Modifying @Transactional @Query` bulk JPQL delete (executes immediately) |
| R11 | `config-server/.../configs/object-storage-service.yaml` *(this session, pre-review)* | inconsistent YAML indentation under `spring:` → config-server 500 → service failed startup; Hikari pool mis-named `Hikari-uniora-auth` | normalized indentation; pool renamed |
| DB1 | **new** `database/AuditLog_Improved.sql` | §16.3 table: plaintext passwords in audit JSON, no-op updates logged, missing composite index, no end-user context path, mutable audit rows, no retention | improved script (original `AuditLog.sql` preserved untouched) |
| DB2 | **new** `database/event_search_view.sql` | the view + `pg_trgm`/`unaccent` extensions required by `EventMapper.searchByKeyword` existed **only in the live database** — fresh environments would break keyword search | reconstructed, clearly marked for verification against `pg_get_viewdef` |

Deliberately **not** changed (behavioral risk > benefit — documented instead): `NullAwareBeanUtils` zero/empty-skipping semantics (§19-R1); `PaginationRequest` dual-based paging quirks (§10.1); authorities-less authentication token (§22.1); reporting-service cross-table reads (§2.2); `InsecureTrustManagerFactory` (§22.2); mixed path+body endpoints kept for FE compatibility (§8.2).

---

## 31. Adding a New Feature (worked example: `Category`)

Follow this order; every snippet is the house style.

**1. Table & indexes** — none to hand-write: the entity below creates `categories` via `ddl-auto: update`, and the audit event trigger auto-attaches `audit_trigger_row`/`audit_trigger_stmt` (§15). Add hand-written indexes only when a real query needs them (in `database/migrations/`). Base audit fields come from the superclass.

**2. Entity**

```java
@Getter @Setter @Builder @Entity
@Table(name = "categories")
@AllArgsConstructor @NoArgsConstructor
public class Category extends AuditActiveEntity {
    @Id
    @SequenceGenerator(name = "category_seq_gen", sequenceName = "category_seq", allocationSize = 1)
    @GeneratedValue(generator = "category_seq_gen", strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "display_order")
    private int displayOrder;
}
```

**3. DTOs** — reuse first: list/dropdown input is plain `SearchFilter`; only the save DTO is new.

```java
@Getter @Setter
public class CategoryReq {
    private Long id;                       // null = create, non-null = update
    @NotBlank private String name;
    @Size(max = 500) private String description;
    private Integer displayOrder;
}

@Getter @Setter @Builder @AllArgsConstructor @NoArgsConstructor
public class CategoryRes {
    private Long id;
    private String name;
    private String description;
    private int displayOrder;
    private boolean isActive;
}
```

**4. Repository**

```java
@Repository
public interface CategoryRepository extends GenericRepo<Category, Long> {
    Optional<Category> findByNameIgnoreCase(String name);
}
```

**5. MyBatis mapper** (list path; annotation SQL, no XML)

```java
@Mapper
public interface CategoryMapper {
    @Select("""
        select c.id as id, c.name as name, c.description as description,
               c.display_order as displayOrder, c.is_active as isActive
        from categories c
        where (#{searchValue} = '' or c.name ilike concat('%', #{searchValue}, '%'))
        order by c.display_order asc
    """)
    Page<CategoryRes> getCategories(@Param("searchValue") String searchValue, Page<CategoryRes> page);
}
```

**6. Service** — the full save/update + list + toggle set (§7 pattern):

```java
@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final NullAwareBeanUtils nullAwareBeanUtils;
    private final String className = this.getClass().getName();

    @Transactional
    public Long saveCategory(CategoryReq req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        categoryRepository.findByNameIgnoreCase(req.getName()).ifPresent(existing -> {
            if (!existing.getId().equals(req.getId())) {
                throw new ResourceAlreadyExistsException("Category already exists");
            }
        });
        Category category = EntityLookupUtil.findByIdOrNew(categoryRepository, req.getId(), Category::new, "Category");
        nullAwareBeanUtils.copyNonNullProperties(req, category);
        if (req.getDisplayOrder() != null) {            // explicit: copy skips 0 (§19-R1)
            category.setDisplayOrder(req.getDisplayOrder());
        }
        return categoryRepository.save(category).getId();
    }

    public PaginatedRes<CategoryRes> listCategories(SearchFilter req, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        return PaginatedResHandler.getPaginatedData(
                categoryMapper.getCategories(req.getSearchValue(), req.getPagination()));
    }

    public CategoryRes getCategoryById(Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Category c = EntityLookupUtil.findInactiveByIdOrThrow(categoryRepository, id, "Category");
        return CategoryRes.builder().id(c.getId()).name(c.getName()).description(c.getDescription())
                .displayOrder(c.getDisplayOrder()).isActive(c.isActive()).build();
    }

    public Long toggleCategory(Long id, String urn) {
        LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null);
        Category c = EntityLookupUtil.findInactiveByIdOrThrow(categoryRepository, id, "Category");
        c.setActive(!c.isActive());
        return categoryRepository.save(c).getId();
    }
}
```

**7. Constants + Controller**

```java
// ApiConstants
public static class Category {
    public static final String CATEGORIES_URL = API_VERSION + "/categories";
}

@RestController
@RequiredArgsConstructor
@RequestMapping(ApiConstants.Category.CATEGORIES_URL)
public class CategoryController extends BaseController {
    private final CategoryService categoryService;

    @PostMapping                                                    // save or update
    public ResponseEntity<GlobalApiRes<?>> saveCategory(@Valid @RequestBody GlobalApiReq<CategoryReq> req,
            @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(categoryService.saveCategory(req.getData(), urn), Message.SAVE, "Category"));
    }

    @PostMapping(GlobalApiConstants.Generic.PAGE)                   // body-only list
    public ResponseEntity<GlobalApiRes<?>> listCategories(@Valid @RequestBody GlobalApiReq<SearchFilter> req,
            @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(categoryService.listCategories(req.getData(), urn), Message.SUCCESS, "Categories fetched"));
    }

    @GetMapping(GlobalApiConstants.Generic.FETCH_BY_ID)             // path-only read
    public ResponseEntity<GlobalApiRes<?>> getCategory(@PathVariable Long id,
            @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(categoryService.getCategoryById(id, urn), Message.SUCCESS, "Category fetched"));
    }

    @PostMapping(GlobalApiConstants.Generic.TOGGLE)                 // path-only action
    public ResponseEntity<GlobalApiRes<?>> toggleCategory(@PathVariable Long id,
            @RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn) {
        return ResponseEntity.ok(successResponse(categoryService.toggleCategory(id, urn), Message.UPDATE, "Category status"));
    }
}
```

**8. The rest of the checklist:** validation is already on the DTO + service + DB unique constraint; exceptions are the shared ones; security — decide authenticated vs whitelisted (admin-managed master data ⇒ authenticated; public dropdown ⇒ add `/api/v1/categories/dropdown` under a `/public` or whitelist entry, commented); audit logging — automatic (event trigger); stored procedure/trigger — not needed for this shape; tests — service unit test for `saveCategory` duplicate/create/update branches + one mapper test (§29). If several sibling entities share this exact shape, graduate to the `MasterDataEntity`/`MasterDataRepo`/generic-helpers pattern instead of copy-pasting (§5).

---

## 32. New Project Checklist

**Bootstrap**
- [ ] Parent pom (dependency management) + `shared-library` copied/renamed; per-module poms
- [ ] Infra compose: postgres / redis / rabbitmq / (minio) / eureka; app compose per service
- [ ] config-server with `configs/<service>.yaml`, env-var placeholders, `fail-fast`; **no secrets committed**
- [ ] Gateway routes + `StripPrefix`, `RequestTracingFilter`, security headers, fallbacks
- [ ] `database/` folder: `AuditLog_Improved.sql` applied per environment; every view/extension/procedure version-controlled; pick a migration tool early (§35)

**Per service**
- [ ] Package layout §4.1; `ApiConstants extends GlobalApiConstants`; `messages.properties` complete
- [ ] JDBC URL has `?ApplicationName=${spring.application.name}`
- [ ] Entities extend `AuditActiveEntity` (or `AuditEntity` for append-only + `JpaRepository`)
- [ ] Repos extend `GenericRepo`; lookups via `EntityLookupUtil`; save/update via `findByIdOrNew`
- [ ] Controllers: body ⇒ `@PostMapping`; one input kind per endpoint; `GlobalApiReq/Res`; URN header
- [ ] Lists/search: `SearchFilter`-family DTO in body → MyBatis `#{}` SQL with DB-side filters → `PaginatedRes`
- [ ] Whitelist entries commented; authorization checks (`assert*`) on every mutating method
- [ ] Notifications via shared event + template enum; publish last in the transaction
- [ ] Tests per §29 order

---

## 33. Pattern Decision Table

| Situation | Do this | Not this |
|---|---|---|
| Endpoint accepts data | `@PostMapping` + `GlobalApiReq<Dto>` body | GET with body; body + path var + params mixed |
| Need pagination/search input | `SearchFilter` (or extend it) | new `XxxPageReq` re-declaring page/size |
| Need id-only input | path variable (action URL) or `IDRequest` body | both at once |
| Create + edit | one `POST`, optional `id`, `findByIdOrNew` | separate APIs (unless §7.3 applies) |
| Simple save/lookup/soft-delete | JPA + `GenericRepo` + `EntityLookupUtil` | hand-written JPQL |
| List/join/filter/report | MyBatis `@Select`, filters in SQL, `Page<T>` | `findAll()` + Java streams |
| Optional SQL filter | `(#{p}::type is null or col = #{p})` | string-built WHERE |
| Dynamic sort | `CASE`-whitelisted `ORDER BY` | `${sortBy}` interpolation |
| Huge fixed multi-step DB job | stored procedure (§14 rules) | 300-line service method of queries |
| Row-change history | DB triggers (already global) | hand-written history rows |
| Business/action history | domain table (e.g. activity log) + events | overloading audit_logs |
| Actor identity | `AuthenticatedUser` bean / `created_by` columns | re-parsing JWT in services |
| Cross-service read | `/internal` API via `MonoWebClient` | other service's tables (except sanctioned reporting) |
| Cross-service side effect | RabbitMQ event (publish last) | synchronous chains of writes |
| Not-found / conflict / forbidden | shared exceptions → handler | try/catch → error DTO |
| New "generic" helper | after the 3rd duplicate, `Supplier`/`Function` based | speculative frameworks, reflection |

---

## 34. Existing Strengths

Worth preserving verbatim in any successor project:

1. **The shared-library concentration** (§5) — response envelope to soft delete to messaging, all one dependency; services contain almost nothing but business logic.
2. **Soft delete solved once** in `GenericRepo` with `#{#entityName}` JPQL overrides — the single best abstraction in the codebase.
3. **Parameterized-SQL discipline:** zero `${}` across every mapper; whitelisted sorting; optional-filter idiom.
4. **The audit trigger system** with DDL-event auto-attachment + app-written audit columns — full row history with zero per-feature effort, including out-of-band DB changes.
5. **Thin controllers, uniformly** — not one business rule in 38 controllers.
6. **Right-sized genericity** — `MasterDataService` generalizes five identical shapes and stops there ("Generic but Not Over-Engineered", §5).
7. **State-machine explicitness** in `EventService`/`BookingService` — guards as named `assert*` methods, workflow verbs as endpoints.
8. **Conditional shared infra beans** (`@ConditionalOnProperty` / `@ConditionalOnClass`) letting each service opt in with a property or dependency.
9. **Traceability plumbing:** URN header end-to-end + gateway trace ids + `ApplicationName`-tagged DB connections.
10. **Sensible degradation at the edges:** payment callbacks, staff tokens, and internal calls each isolated from the main JWT gate with documented whitelist entries.

---

## 35. Current Risks

Ordered by severity; none silently "fixed" where behavior could change:

1. **No schema migrations** — `ddl-auto: update` + hand-run SQL. Column renames/drops silently diverge across environments; the search view was only in the live DB (now reconstructed, DB2). 💡 Adopt Flyway/Liquibase; baseline the current schema; move `database/*.sql` into it.
2. **Admin endpoints rely on "authenticated" only** — no authorities on the token (§22.1); a logged-in customer calling `/api/v1/admin/...` on a service whose admin methods lack a `userType` check would succeed. 💡 Add authorities mapping + `@PreAuthorize`, or at minimum an admin-guard interceptor for `/admin/**` paths.
3. **Internal endpoints are network-trust only** (`/api/v1/internal/**` whitelisted). Fine on a private compose network; add a service-to-service secret header or mTLS before any shared/exposed deployment.
4. **Audit log stores secrets** until `AuditLog_Improved.sql` is applied (original triggers capture `users.password` etc.). Apply DB1 promptly; consider purging historical rows' sensitive keys.
5. **Shared database across services** (§2.2) — acceptable now, but undocumented ownership will rot; enforce the owner-writes rule in review.
6. **Zero tests** (§29) — the `UserMapper` join bug lived in production paths precisely because nothing exercised it.
7. **Trust-all TLS in `getClientConfigWithHttps`** (§22.2) — sandbox-only; must be environment-gated before production.
8. **`NullAwareBeanUtils` zero/empty skipping** (§19-R1) — a data-loss-shaped foot-gun for future fields that legitimately hold `0`/`""`; every new save flow must remember the explicit-set idiom.
9. **Whitelist breadth** — `/api/v1/master/**`, `/api/v1/files/**`, `/api/v1/staff/**` are fully public; each is justified today, but the list only ever grows. Re-audit quarterly.
10. **RabbitMQ publish inside transactions** (§25) — ghost-notification window on rollback; adopt an outbox if notification correctness ever becomes contractual.

---

## 36. Recommended Standard (the short version to enforce in review)

1. Body ⇒ `POST`; one input kind per endpoint; envelope everything (`GlobalApiReq`/`GlobalApiRes`); URN header always.
2. Reuse shared DTOs (`SearchFilter`, `PaginationRequest`, `IDRequest`, `DropdownRes`) before creating any request/response class; new filters extend `SearchFilter`.
3. One `POST` save-or-update per resource through `EntityLookupUtil.findByIdOrNew(repo, id, T::new, "Label")`; duplicates checked with update-exclusion; system fields set only in the create branch; map with `copyNonNullProperties` (+ explicit sets for zero-able fields).
4. Entities extend `AuditActiveEntity` + repos extend `GenericRepo` (or `AuditEntity` + `JpaRepository` for append-only) — never mix the pairing.
5. Reads that return lists/joins/aggregates are MyBatis `@Select` with `#{}` only, soft-delete + ownership + filters **in SQL**, `Page<T>` pagination, CASE-whitelisted sorting.
6. Services: `@RequiredArgsConstructor`, `LOG.info` first line, `assert*` guards, `@Transactional` writes, publish events last, return DTOs/ids.
7. Exceptions: throw the shared types; let `CustomExceptionHandler` render; never catch-to-500 in business code.
8. Every DB object (table beyond ddl-auto, view, trigger, function, index) lives in `database/` under version control; audit triggers stay attached to every table; apply `AuditLog_Improved.sql` semantics (redaction, immutability, retention) everywhere.
9. Config via config-server YAML + env-var placeholders; no secrets in the repo; public paths whitelisted with a comment.
10. Same rules, monolith or microservices — modules keep the boundaries services would have.

---

## Appendix A: Representative Files Analyzed

**shared-library** (all 63 files read; key evidence): `base/controller/BaseController.java`, `base/entity/{BaseEntity,AuditEntity,AuditActiveEntity}.java`, `base/repository/GenericRepo.java`, `utils/EntityLookupUtil.java`, `utils/common/{LOG,AppUtil,NullAwareBeanUtils,StringUtils}.java`, `utils/handler/PaginatedResHandler.java`, `utils/annotation/ValidEnum.java` + `impl/EnumValidator.java`, `utils/web_client/MonoWebClient.java`, `dto/req/{GlobalApiReq,PaginationRequest,SearchFilter,DateRangeFilter,IDRequest}.java`, `dto/res/{GlobalApiRes,PaginatedRes,DropdownRes}.java`, `dto/AuthenticatedDetail.java`, `dto/event/NotificationEvent.java`, `enums/{Message,ViolationType}.java`, `exception/*` (all 9 + `CustomExceptionHandler.java`), `config/{CustomMessageSource,GsonConfig,MyBatisConfig,WebClientConfig}.java`, `config/security/{SecurityConfig,PublicSecurityConfig,AuthEntryPoint,CorsConfig}.java`, `config/security/jwt/{JwtService,JwtAuthFilter}.java`, `config/security/interceptor/{AuthInterceptor,InterceptorConfig}.java`, `config/auditing/{AuthenticatedUser,AuditorsInfo}.java`, `config/rabbitmq/RabbitMQConfig.java`, `messaging/NotificationPublisher.java`.

**auth-service:** `constants/ApiConstants.java`, `controller/{AuthController,AuditLogsController}.java` (+ Admin/Internal/User controllers surveyed), `service/{AuthService,AdminUserService,AuditLogsService}.java`, `mapper/{UserMapper,AuditLogMapper}.java`, `entity/{User,Role,UserRole}.java`, `resources/messages.properties`.

**event-management-service:** `constants/ApiConstants.java`, `controller/EventController.java` (+ 25 controllers surveyed), `service/{EventService,MasterDataService,BookingService,TicketTypeService,DiscountCodeService,EventStaffService}.java` (+ payment/, schedulers surveyed), `mapper/{EventMapper,MasterDataMapper}.java`, `entity/{Event,EventTag,MasterDataEntity,TicketType,Booking}.java`, `repo/{EventTagRepository,MasterDataRepo}.java`, `client/AuthServiceClient.java`, `config/StaffAuthInterceptor.java` (role noted).

**notification-service:** `consumer/NotificationConsumer.java`, `service/{NotificationService,NotificationTemplateService,EmailService}.java` (surveyed), `resources/templates/`.

**object-storage-service:** `controller/*` (upload/delete/url/file endpoints), MinIO config props.

**reporting-service:** `mapper/ReportMapper.java`, service/controller surveyed.

**gateway:** `filter/{RequestTracingFilter,SecurityHeadersFilter}.java`, `exception/GlobalExceptionHandler.java`, `controller/FallbackController.java` (surveyed), `resources/application.yaml`.

**Infrastructure:** root `pom.xml`, `docker-compose.yml`, `docker-compose.infra.yml`, `config-server/src/main/resources/configs/*.yaml` (all seven), `eureka-server` (surveyed).

**Database:** `AuditLog.sql` (root — analyzed line-by-line), new `database/AuditLog_Improved.sql`, new `database/event_search_view.sql`.
