# CLAUDE.md — Auth Service (Backend)

## Project Overview

This is the **auth-service** microservice in the Uniora Event Orchestration platform. It handles authentication, user management, and organizer verification. It runs behind a Spring Cloud Gateway and registers with Eureka for service discovery.

## Tech Stack

- Java 17+, Spring Boot 3.x, Spring Security 6.x
- PostgreSQL database
- MyBatis Plus (pagination, complex queries) + JPA/Hibernate (CRUD, entity mapping)
- JWT-based authentication (access + refresh tokens, blacklisting)
- Microservice architecture: Gateway (8080) → Auth Service (8090) via Eureka

## Architecture

```
Gateway (:8080) → strips /auth prefix → Auth Service (:8090)
```

All requests arrive at gateway as `/auth/api/v1/...` and reach this service as `/api/v1/...`.

## Package Structure

```
com.uniora.auth_service
├── config/security/       # UserDetailInfo, UserDetailInfoService
├── constants/             # ApiConstants (extends GlobalApiConstants)
├── controller/            # AuthController, AdminController
├── dto/req/               # Request DTOs (AuthReq, RegisterReq, ChangeRoleReq, etc.)
├── dto/res/               # Response DTOs (AuthRes, UserRes, OrganizerVerificationRes)
├── entity/                # User, Role, UserRole (JPA entities)
├── enums/                 # Message enum, user/ subfolder for UserType, UserStatus, VerificationStatus
├── mapper/                # UserMapper (MyBatis interface with @Select SQL)
├── repo/                  # JPA repositories (UserRepository, RoleRepository, UserRoleRepository)
├── service/               # AuthService, AdminUserService, AdminSeeder
```

## Shared Library (`com.uniora.shared_library`)

Lives in a separate module, provides:
- `BaseController` — `successResponse(data, Message, description)` method
- `GlobalApiReq<T>` — wraps request body as `{ data: T }`
- `GlobalApiRes<T>` — standard response: `{ success, message, data, statusCode }`
- `PaginatedRes<T>` — `{ content, page, size, totalPages, totalElements }`
- `SearchFilter` — extends `PaginationRequest` (page, size) extends `DateRangeFilter` (fromDate, toDate), adds `searchValue`
- `SecurityConfig` — JWT filter chain, CORS, password encoder
- `JwtAuthFilter` — extracts/validates JWT from Authorization header, skips when no token present
- `AuthInterceptor` — validates `URN` and `deviceId` headers on every request
- `AuthenticatedUser` — request-scoped bean holding current user info
- `EntityLookupUtil.findByIdOrThrow()` — generic entity lookup
- `PaginatedResHandler.getPaginatedData()` — converts MyBatis `Page<T>` to `PaginatedRes<T>`
- `LOG.info(urn, className, methodName, message, data)` — structured logging
- `CustomMessageSource` — resolves message codes from `messages.properties`

## Coding Patterns

### Controllers
- Extend `BaseController`
- Every endpoint takes `@RequestHeader(name = GlobalAppConstants.HEADER_NAME_URN) String urn`
- Request bodies wrapped in `GlobalApiReq<T>`: `@Valid @RequestBody GlobalApiReq<SomeReq> req`
- Exception: `LogoutReq` is NOT wrapped in `GlobalApiReq`
- Return `successResponse(data, Message.SUCCESS, "description")`
- Use wildcard `GlobalApiRes<?>` for most return types

### Services
- `@Service @RequiredArgsConstructor`
- Every method starts with: `LOG.info(urn, className, AppUtil.getMethodName(), GlobalAppConstants.REQUEST, null)`
- Use `EntityLookupUtil.findByIdOrThrow(repo, id, "Entity name")` for lookups
- Paginated queries: use MyBatis mapper returning `Page<T>`, then `PaginatedResHandler.getPaginatedData(page)`
- Transactional writes: `@Transactional` from `jakarta.transaction`

### Entities
- Extend `AuditActiveEntity` (provides createdBy, createdDate, modifiedBy, modifiedDate, isActive)
- Use `@SequenceGenerator` + `@GeneratedValue(strategy = SEQUENCE)` for IDs
- `@Builder @Getter @Setter @AllArgsConstructor @NoArgsConstructor`
- Document references stored as `Long` IDs (e.g., `verificationDocumentId` → stored_object.id in document-service)

### DTOs
- Request DTOs: `@Getter @Setter`, validation with `@NotBlank`, `@Email`, etc.
- Response DTOs: `@Getter @Setter @Builder @AllArgsConstructor @NoArgsConstructor`
- Filter DTOs extend `SearchFilter` for pagination/search

### Enums
- `UserType`: SUPER_ADMIN, EVENT_ORGANIZER, EVENT_MANAGER, CUSTOMER, VOLUNTEER, TICKET_INSPECTOR
- `UserStatus`: ACTIVE(1), INACTIVE(0), DELETED(-1) — stored as int in DB
- `VerificationStatus`: PENDING, VERIFIED, REJECTED
- `Message`: maps to message codes in `messages.properties` (e.g., `SUCCESS("request.success")`)

### MyBatis Mapper
- Interface annotated with `@Mapper`
- Raw SQL via `@Select` annotations
- Pagination via MyBatis Plus `Page<T>` parameter
- Returns DTOs directly (not entities) — column aliases match DTO field names
- Status mapped via CASE expression in SQL

## API Endpoints

### Auth (base: `/api/v1`, no auth required)
| Method | Path | Body | Notes |
|--------|------|------|-------|
| POST | /login | `GlobalApiReq<AuthReq>` | Returns AuthRes with tokens |
| POST | /register | `GlobalApiReq<RegisterReq>` | userType determines flow |
| POST | /refresh-token | `GlobalApiReq<RefreshTokenReq>` | |
| POST | /logout | `LogoutReq` (NO wrapper) | bearerToken + refreshToken |
| POST | /change-password | `GlobalApiReq<ChangePasswordReq>` | Requires auth |

### Admin (base: `/api/v1/admin`, auth required)
| Method | Path | Body | Notes |
|--------|------|------|-------|
| POST | /users | `GlobalApiReq<SearchFilter>` | Paginated. Use POST not GET |
| GET | /users/{id} | — | |
| PATCH | /change-role | `GlobalApiReq<ChangeRoleReq>` | { userId, roleCode } |
| PATCH | /users/{id}/toggle-status | — | Path variable only |
| DELETE | /users/{id} | — | Soft delete (status → DELETED) |
| PATCH | /users/reset-password | `GlobalApiReq<ResetPasswordReq>` | { userId, password } |
| POST | /organizers/pending | `GlobalApiReq<OrganizersFilterReq>` | { searchValue, verificationStatus, page, size } |
| GET | /organizers/{id} | — | |
| POST | /organizers/approval | `GlobalApiReq<ToggleOrganizerApprovalReq>` | { id, isApproved, note } |

## Required Headers (all requests)

```
URN: <uuid>                    # Unique request number for tracing
deviceId: WEB_ADMIN_PORTAL     # Must start with "WEB_" or "MBL_"
Content-Type: application/json
Authorization: Bearer <token>  # For authenticated endpoints
```

## Database Tables

- `users` — main user table, includes verification fields
- `role` — role definitions (SUPER_ADMIN, CUSTOMER, EVENT_ORGANIZER, etc.)
- `user_role` — junction table (user_id, role_id, is_active)
- `stored_object` — managed by document-service, referenced by ID only

## Key Business Rules

- Admin is pre-seeded via `AdminSeeder` on startup
- Customer registration: auto-active, no verification
- Organizer registration: requires `verificationDocumentId`, status starts as PENDING
- Organizer cannot create events until `verificationStatus = VERIFIED`
- Event staff (EVENT_MANAGER, VOLUNTEER, TICKET_INSPECTOR) are ephemeral — created per-event in event-management-service (not here)
- Document storage: upload to document-service first, get back `storedObjectId`, reference that ID in auth-service entities
- Delete = soft delete (status set to DELETED, not row removal)
- Toggle status flips between ACTIVE(1) and INACTIVE(0)

## messages.properties

All response messages are resolved from `src/main/resources/messages.properties` via `CustomMessageSource`. Every message code used in `Message` enum must exist in this file.

## Common Issues

- GET endpoints with `@RequestBody` don't work from browsers (fetch API strips GET body). Use POST for list/search endpoints.
- `ApiConstants` URL concatenation: watch for missing `/` between segments
- Shared library's `SecurityConfig` is conditional on `security.jwt.enabled=true` (default). Gateway sets it to `false`.
- The `AuthInterceptor` validates URN/deviceId on ALL requests including public ones — ensure frontend always sends these headers.
