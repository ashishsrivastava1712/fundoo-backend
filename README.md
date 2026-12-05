# Fundoo Notes — Backend Service

A full-featured, production-style **Spring Boot 4 / Java 21** REST API backend for **Fundoo Notes** (a Google Keep–inspired note-taking platform), authored by **Ashish Srivastava**.

It provides JWT-secured authentication with email verification, Redis-backed logout token blacklisting and OTP password recovery, full Notes/Labels/Reminders management, asynchronous event processing via **ActiveMQ (JMS)** and **RabbitMQ (AMQP)**, Spring Caching, **Spring Batch** Excel (`.xlsx`) bulk note imports via Apache POI, and **Spring AOP** logging and execution-time monitoring.

> **Branching Convention:** This repository follows GitFlow. The `main` branch holds the project documentation (`README.md`) and `.gitignore`. The complete Spring Boot source code and full 1-to-1 JUnit 5 test suite reside on the `develop` branch.

---

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [Key Features](#2-key-features)
3. [Tech Stack](#3-tech-stack)
4. [System Architecture (Detailed)](#4-system-architecture-detailed)
5. [How to Connect Backend to Frontend](#5-how-to-connect-backend-to-frontend)
6. [Complete Project Structure](#6-complete-project-structure)
7. [Test Folders, Packages & Complete Test Suite Inventory](#7-test-folders-packages--complete-test-suite-inventory)
8. [REST API Reference](#8-rest-api-reference)
9. [Prerequisites & Setup Instructions](#9-prerequisites--setup-instructions)
10. [Execution Steps](#10-execution-steps)
10b. [How to Clone, Set Up & Run (For Other Users)](#how-to-clone-set-up--run-for-other-users)
10a. [How to Start the Application](#how-to-start-the-application)
11. [Testing Instructions](#11-testing-instructions)
12. [Author](#12-author)

---

## 1. Project Overview

**Fundoo Notes Backend** powers the server-side API, security, persistence, caching, batch processing, and messaging infrastructure for the Fundoo Notes web application (`fundoo-frontend`).

Every user owns isolated notes, custom labels, and scheduled reminders. Requests are authenticated via stateless HMAC-SHA JWT tokens validated against a Redis revocation blacklist, persisted in MySQL through Spring Data JPA, accelerated with Spring Cache, instrumented via Spring AOP aspects, and integrated with ActiveMQ and RabbitMQ for decoupled asynchronous workflows.

---

## 2. Key Features

- **Authentication & Account Security**
  - User registration with BCrypt password hashing (`spring-security-crypto`) and duplicate email protection.
  - Stateless JWT authentication (`jjwt 0.13.0`, HMAC-SHA signing) passed via `Authorization: Bearer <token>`.
  - **Email Verification:** Registration publishes a `UserRegistrationEvent` to **ActiveMQ (JMS)**; `UserRegistrationEventConsumer` generates a signed verification token and dispatches an HTML verification link via **Gmail SMTP** (`JavaMailSender`) pointing to `${app.frontend.url}/verify-email?token=<token>`.
  - **Logout Token Blacklisting:** Logging out stores `BLACKLIST:<jwt>` in **Redis** with TTL matching the token expiration so revoked tokens are immediately rejected by `AuthenticatedUserResolver`.
  - **Forgot & Reset Password:** Generates a 6-digit `SecureRandom` OTP persisted in **Redis** (`OTP:<email>`, 5-minute TTL), sends an HTML OTP email via SMTP, validates the OTP, and updates the BCrypt password hash.
- **Notes Management**
  - Full CRUD (`POST`, `GET`, `PUT`, `DELETE`) scoped strictly to the authenticated owner.
  - Custom note colours (`color`), **Pin / Unpin**, **Archive / Unarchive**, **Trash / Restore**, and permanent deletion of trashed notes.
  - Note responses hydrate attached labels and scheduled reminder timestamps.
  - **Spring Cache** (`@Cacheable` / `@CacheEvict` on `"notes"`) speeds up repeated note reads and automatically evicts stale entries on note, label, or reminder mutations.
- **Labels & Organization**
  - Create, list (alphabetically sorted), rename (case-insensitive duplicate protection), and delete labels (automatically detaching from all user notes).
  - Many-to-many assignment and removal of labels on user-owned notes (`note_labels` join table).
- **Reminders & Event-Driven Notifications**
  - Schedule, list (chronologically ordered), reschedule, and delete note reminders (one active reminder per note; creating a reminder on a note that already has one reschedules it).
  - Creating or updating a reminder publishes a `ReminderEvent` to **RabbitMQ** (`fundoo.reminder.exchange` → `reminder.created` → `fundoo.reminder.queue`), consumed by `RabbitMQReminderConsumer`.
- **Spring Batch & Bulk Excel Import**
  - Triggerable batch job (`noteProcessingJob`) via `POST /api/batch/run`.
  - Authenticated `.xlsx` upload endpoint (`POST /api/batch/import/notes`) powered by **Apache POI (`poi-ooxml`)** and **Spring Batch** (`excelNoteImportJob`) to bulk-import notes for the logged-in user.
- **Cross-Cutting Concerns (AOP, CORS & Observability)**
  - `LoggingAspect`: Centralized `@Before` and `@After` execution logging across `com.fundoo.notes.service..*`.
  - `PerformanceAspect`: `@Around` execution-time profiling (in milliseconds) for service methods.
  - `GlobalExceptionHandler`: Standardized `ApiErrorResponseDto` error payloads across validation and domain exceptions.
  - `CorsConfig`: Configured for frontend clients on `http://localhost:5173` (Vite) and `http://localhost:3000`.
  - **Spring Boot Actuator** endpoints (`/actuator/health`) for runtime health verification.

---

## 3. Tech Stack

| Category | Technology |
| :--- | :--- |
| **Language & Runtime** | Java 21 LTS |
| **Framework** | Spring Boot 4.1.2 (`webmvc`, `data-jpa`, `validation`, `actuator`) |
| **Database & ORM** | MySQL 8+ (`mysql-connector-j`) + Hibernate / Spring Data JPA |
| **Security & Auth** | `spring-security-crypto` (BCrypt), `io.jsonwebtoken` JJWT `0.13.0` |
| **Caching & Key-Value Store** | Redis (`spring-boot-starter-data-redis`) & Spring Cache (`spring-boot-starter-cache`) |
| **Messaging (JMS)** | Apache ActiveMQ (`spring-boot-starter-activemq`) |
| **Messaging (AMQP)** | RabbitMQ (`spring-boot-starter-amqp`) |
| **Email** | Spring Mail (`spring-boot-starter-mail`, Gmail SMTP / STARTTLS) |
| **Batch & Excel** | Spring Batch (`spring-boot-starter-batch`) + Apache POI `poi-ooxml` `5.4.1` |
| **AOP** | AspectJ (`spring-boot-starter-aspectj`) |
| **Testing** | JUnit 5, Mockito, Spring Boot Test (`webmvc-test`, `data-jpa-test`, `validation-test`, `actuator-test`) |
| **Build & Container** | Apache Maven (`mvnw` / `mvnw.cmd`), Docker (`Dockerfile`) |

---

## 4. System Architecture (Detailed)

### 4.1 End-to-End Full-Stack & Infrastructure Architecture

```mermaid
flowchart TB
    subgraph ClientTier["Client Tier (fundoo-frontend — Port 5173)"]
        Browser["React 19 + Vite SPA"]
        Axios["apiClient (Axios)<br/>Auto-attaches Authorization: Bearer JWT"]
        Browser --> Axios
    end

    subgraph WebTier["Presentation & Web Tier (Spring Boot — Port 8080)"]
        CORS["CorsConfig<br/>Allowed: localhost:5173, localhost:3000"]
        Controllers["REST Controllers (7)<br/>User | Note | Label | Reminder | Redis | BatchJob | ExcelImport"]
        DTOs["Request & Response DTOs (15)<br/>Jakarta Bean Validation (@Valid)"]
        ExHandler["GlobalExceptionHandler<br/>ApiErrorResponseDto"]
        CORS --> Controllers
        Controllers --> DTOs
        Controllers -.-> ExHandler
    end

    subgraph BusinessTier["Business Logic & Cross-Cutting Tier"]
        AuthResolver["AuthenticatedUserResolver + JwtTokenService<br/>Validates JWT & Checks Redis Blacklist"]
        Services["Service Layer (12 Interfaces / 15 Implementations)<br/>User | Account | Note | Label | Reminder | Otp | Password | Redis | Email"]
        AOP["Spring AOP Aspects<br/>LoggingAspect & PerformanceAspect"]
        Cache["Spring Cache (@Cacheable / @CacheEvict)<br/>Cache Region: notes"]
        Batch["Spring Batch + Apache POI<br/>noteProcessingJob & excelNoteImportJob"]
        Controllers --> Services
        Controllers --> Batch
        Services --> AuthResolver
        AOP -.-> Services
        Cache -.-> Services
    end

    subgraph DataTier["Persistence & Infrastructure Tier"]
        Repos["Spring Data JPA Repositories (4)<br/>User | Note | Label | Reminder"]
        MySQL[("MySQL 8<br/>Database: fundoo_notes")]
        Redis[("Redis :6379<br/>OTP:<email> & BLACKLIST:<jwt>")]
        ActiveMQ["ActiveMQ JMS :61616<br/>Queue: user.registration.queue"]
        RabbitMQ["RabbitMQ AMQP :5672<br/>Exchange: fundoo.reminder.exchange<br/>Queue: fundoo.reminder.queue"]
        SMTP["Gmail SMTP :587<br/>Verification & OTP Emails"]

        Services --> Repos
        Batch --> Repos
        Repos --> MySQL
        AuthResolver --> Redis
        Services --> Redis
        Services -->|UserRegistrationEvent| ActiveMQ
        ActiveMQ -->|UserRegistrationEventConsumer| SMTP
        Services -->|OTP Reset Email| SMTP
        Services -->|ReminderEvent| RabbitMQ
        RabbitMQ --> RemConsumer["RabbitMQReminderConsumer"]
    end

    Axios -->|HTTP REST + JSON + Bearer JWT| CORS
```

### 4.2 Request Lifecycle & Authentication Sequence

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant FE as React Frontend (:5173)
    participant API as User/Note Controller (:8080)
    participant Auth as AuthenticatedUserResolver & JwtTokenService
    participant Redis as Redis (:6379)
    participant Svc as NoteServiceImpl (Cached + AOP)
    participant DB as MySQL (fundoo_notes)

    User->>FE: Submit Login (email, password)
    FE->>API: POST /api/users/login
    API->>DB: Verify user exists, email verified & BCrypt match
    DB-->>API: User record
    API-->>FE: 200 OK { token: "<JWT>" }
    FE->>FE: Store JWT in localStorage (token.js)

    User->>FE: Open Dashboard / Create Note
    FE->>API: GET /api/notes (Header: Authorization: Bearer <JWT>)
    API->>Auth: resolveUser(authorizationHeader)
    Auth->>Redis: Check BLACKLIST:<JWT>
    Redis-->>Auth: Not blacklisted
    Auth->>Auth: Validate JWT signature & extract subject email
    Auth->>DB: findByEmail(email)
    DB-->>Auth: Authenticated User
    API->>Svc: getAllNotes(token) [AOP logs + times call]
    Svc->>DB: findByUserId(userId) (or return cached "notes")
    DB-->>Svc: List<Note> (with Labels & Reminder)
    Svc-->>API: List<NoteResponseDto>
    API-->>FE: 200 OK JSON Array
```

### 4.3 Event-Driven Flows (ActiveMQ & RabbitMQ)

```mermaid
sequenceDiagram
    autonumber
    participant Client as Frontend / API Client
    participant UserSvc as UserServiceImpl
    participant AMQ as ActiveMQ (user.registration.queue)
    participant RegCons as UserRegistrationEventConsumer
    participant SMTP as Gmail SMTP
    participant RemSvc as ReminderServiceImpl
    participant RMQ as RabbitMQ (fundoo.reminder.exchange)
    participant RemCons as RabbitMQReminderConsumer

    Client->>UserSvc: POST /api/users/register
    UserSvc->>AMQ: Publish UserRegistrationEvent
    AMQ->>RegCons: Deliver event asynchronously
    RegCons->>SMTP: Send HTML verification email (link to :5173/verify-email?token=...)

    Client->>RemSvc: POST /api/reminders
    RemSvc->>RMQ: Publish ReminderEvent (routingKey: reminder.created)
    RMQ->>RemCons: Deliver reminder event
```

### 4.4 Layer-by-Layer Responsibilities

| Layer | Package | Responsibility |
| :--- | :--- | :--- |
| **Web / REST** | `com.fundoo.notes.controller` | Exposes HTTP endpoints, validates payloads with `@Valid`, extracts `Authorization` headers, returns HTTP status codes (`200`, `201`, `404`). |
| **DTOs** | `com.fundoo.notes.dto.request` & `dto.response` | Decouples external JSON contracts from JPA entities; enforces Jakarta Bean Validation constraints (`@NotBlank`, `@Email`, `@Size`, `@Future`, `@NotNull`). |
| **Service Contracts** | `com.fundoo.notes.service` | Defines clean interfaces for business operations, token handling, OTPs, caching, email, and event publishing. |
| **Service Impls** | `com.fundoo.notes.service.impl` | Encapsulates business rules, ownership checks (`AuthenticatedUserResolver`), cache eviction, Redis/SMTP/JMS/RabbitMQ integration. |
| **Persistence** | `com.fundoo.notes.repository` & `entity` | JPA entities (`User`, `Note`, `Label`, `Reminder`) and Spring Data repositories mapped to MySQL tables (`users`, `notes`, `labels`, `note_labels`, `reminders`). |
| **Events** | `com.fundoo.notes.event` | Serializable event payloads (`UserRegistrationEvent`, `ReminderEvent`) passed over ActiveMQ and RabbitMQ. |
| **Cross-Cutting** | `com.fundoo.notes.aspect`, `config`, `exception` | AOP logging & performance profiling, infrastructure bean configuration (CORS, Redis, Cache, Batch, Excel, JMS, RabbitMQ, BCrypt, Jackson), and centralized exception mapping. |

---

## 5. How to Connect Backend to Frontend

This backend (`fundoo-backend`) is built to connect directly with the companion React application (`https://github.com/ashishsrivastava1712/fundoo-frontend`). Follow these steps to run both repositories together end-to-end:

### Step 1: Verify Backend CORS & Frontend URL Settings
1. **CORS (`src/main/java/com/fundoo/notes/config/CorsConfig.java`)** is pre-configured to allow the Vite dev server and CRA ports:
   ```java
   registry.addMapping("/**")
           .allowedOrigins("http://localhost:5173", "http://localhost:3000")
           .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
           .allowedHeaders("*")
           .allowCredentials(true);
   ```
   > If you run the frontend on a different port or deployed domain (e.g., Vercel), add that origin to `.allowedOrigins(...)` in `CorsConfig.java`.

2. **Email Verification Redirect URL (`app.frontend.url`)**:
   - The backend generates email verification links pointing to `${app.frontend.url}/verify-email?token=<jwt>` (defaults to `http://localhost:5173`).
   - Make sure `app.frontend.url` matches the running frontend URL so clicking the verification link opens `VerifyEmailPage` in the browser.

### Step 2: Start Infrastructure & Launch Backend (`Port 8080`)
1. Ensure **MySQL** (`localhost:3306`, database `fundoo_notes`), **Redis** (`localhost:6379`), **ActiveMQ** (`localhost:61616`), and **RabbitMQ** (`localhost:5672`) are running.
2. Start the Spring Boot server:
   ```bash
   # Windows
   .\mvnw.cmd spring-boot:run

   # macOS / Linux
   ./mvnw spring-boot:run
   ```
3. Confirm the backend is live by checking:
   ```bash
   curl http://localhost:8080/actuator/health
   # Expected: {"status":"UP"}
   ```

### Step 3: Point `fundoo-frontend` to the Backend (`Port 5173`)
1. Clone and switch to `develop` in `fundoo-frontend`:
   ```bash
   git clone https://github.com/ashishsrivastava1712/fundoo-frontend.git
   cd fundoo-frontend
   git checkout develop
   npm install
   ```
2. Create a `.env` file in the root of `fundoo-frontend` (from `.env.example`):
   ```env
   VITE_API_BASE_URL=http://localhost:8080
   ```
   > **Important:** Do **not** append `/api` to `VITE_API_BASE_URL` — the frontend service modules (`authService.js`, `noteService.js`, `labelService.js`, `reminderService.js`) already prefix every endpoint with `/api/...`.

3. Start the Vite dev server:
   ```bash
   npm run dev
   ```
   Open **`http://localhost:5173`** in your browser.

### Step 4: How Communication Works at Runtime
- **Axios Client (`src/utils/apiClient.js`)** reads `import.meta.env.VITE_API_BASE_URL` (`http://localhost:8080`).
- On login (`POST /api/users/login`), the backend returns `{ "token": "<jwt>" }`; the frontend saves it in `localStorage` via `token.js`.
- Every subsequent request automatically includes:
  ```http
  Authorization: Bearer <jwt>
  Content-Type: application/json
  ```
- On protected endpoints, the backend's `AuthenticatedUserResolver` validates the token signature and verifies it is not present in Redis (`BLACKLIST:<jwt>`).
- If a token expires or is blacklisted (`401 Unauthorized`), the frontend Axios response interceptor automatically clears `localStorage` and redirects the user to `/login`.

### Step 5: End-to-End Verification Checklist & Troubleshooting

| Symptom | Likely Cause | Fix |
| :--- | :--- | :--- |
| Browser console shows `CORS policy` error | Frontend running on an unlisted port/origin | Run Vite on `http://localhost:5173` or add the origin to `CorsConfig.java` |
| `404 Not Found` on `/api/api/users/login` | `/api` accidentally included in `VITE_API_BASE_URL` | Set `VITE_API_BASE_URL=http://localhost:8080` (no trailing `/api`) |
| `401 Unauthorized` immediately after login | Token expired, invalid `JWT_SECRET`, or Redis unavailable | Confirm Redis is running on `localhost:6379` and `JWT_SECRET` is configured |
| `ERR_CONNECTION_REFUSED` | Backend not running on port `8080` | Start backend via `.\mvnw.cmd spring-boot:run` and verify `/actuator/health` |
| Email verification link doesn't open app | `app.frontend.url` mismatch | Set `app.frontend.url=http://localhost:5173` (or your frontend origin) |

---

## 6. Complete Project Structure

```text
fundoo-backend/
├── Dockerfile
├── pom.xml
├── mvnw / mvnw.cmd
├── .mvn/wrapper/maven-wrapper.properties
└── src/
    ├── main/
    │   ├── java/com/fundoo/notes/               (76 production Java files across 12 packages)
    │   │   ├── FundooNotesApplication.java
    │   │   ├── aspect/                          (2 files)
    │   │   ├── config/                          (9 files)
    │   │   ├── controller/                      (7 files)
    │   │   ├── dto/request/                     (9 files)
    │   │   ├── dto/response/                    (6 files)
    │   │   ├── entity/                          (4 files)
    │   │   ├── event/                           (2 files)
    │   │   ├── exception/                       (5 files)
    │   │   ├── repository/                      (4 files)
    │   │   ├── service/                         (12 interfaces)
    │   │   └── service/impl/                    (15 implementations)
    │   └── resources/
    │       └── application.properties
    └── test/
        └── java/com/fundoo/notes/               (79 test Java files across all 12 packages)
            ├── FundooNotesApplicationTests.java
            ├── PasswordHashGeneratorTest.java
            ├── aspect/                          (2 test files)
            ├── config/                          (9 test files)
            ├── controller/                      (7 test files)
            ├── dto/request/                     (10 test files: 9 per-DTO + 1 aggregate)
            ├── dto/response/                    (7 test files: 6 per-DTO + 1 aggregate)
            ├── entity/                          (4 test files)
            ├── event/                           (2 test files)
            ├── exception/                       (5 test files)
            ├── repository/                      (4 test files)
            ├── service/                         (12 test files)
            └── service/impl/                    (15 test files)
```

---

## 7. Test Folders, Packages & Complete Test Suite Inventory

### Explicit Test Coverage Status
- **Are test folders and packages present?** **YES.**
- **Location:** `src/test/java/com/fundoo/notes/` (on the `develop` branch).
- **1-to-1 Mirroring:** **100% coverage** — every single package under `src/main/java/com/fundoo/notes/` has a matching package under `src/test/java/com/fundoo/notes/`, and **every single one of the 76 production `.java` files has a dedicated corresponding `*Test.java` / `*Tests.java` file** (plus 3 helper/aggregate suites = **79 test classes total**).
- **Verified Unit Test Run:** **74 unit test classes / 263 test cases passing (`0 failures, 0 errors`)** completely offline with JUnit 5 + Mockito; **4 `@DataJpaTest` repository classes** + **1 `@SpringBootTest` context class** verify live JPA/MySQL integration.

### 7.1 Test Package Summary Table

| # | Test Package (`src/test/java/com/fundoo/notes/...`) | Test Folder Exists? | Main Files | Test Files | Test Strategy |
| :-: | :--- | :---: | :-: | :-: | :--- |
| 1 | *(root)* `com.fundoo.notes` | Yes | 1 | 2 | `@SpringBootTest` context load + BCrypt hash generator |
| 2 | `aspect` | Yes | 2 | 2 | Pure JUnit 5 + Mockito (`JoinPoint` / `ProceedingJoinPoint`) |
| 3 | `config` | Yes | 9 | 9 | Pure JUnit 5 + Mockito bean & configuration verification |
| 4 | `controller` | Yes | 7 | 7 | Pure JUnit 5 + Mockito controller unit tests |
| 5 | `dto.request` | Yes | 9 | 10 | Jakarta Validation (`Validator`) + getters/setters per DTO |
| 6 | `dto.response` | Yes | 6 | 7 | Constructor, field mapping, getters/setters per DTO |
| 7 | `entity` | Yes | 4 | 4 | Entity constructors, lifecycle defaults, relationships |
| 8 | `event` | Yes | 2 | 2 | Event payload construction, getters, setters |
| 9 | `exception` | Yes | 5 | 5 | Custom exception messages + `GlobalExceptionHandler` status codes |
| 10 | `repository` | Yes | 4 | 4 | `@DataJpaTest` JPA query & persistence integration tests |
| 11 | `service` | Yes | 12 | 12 | Service interface contract & implementation binding tests |
| 12 | `service.impl` | Yes | 15 | 15 | Pure JUnit 5 + Mockito business logic, auth, caching, messaging |
| | **Total** | **All 12 Packages** | **76** | **79** | **100% 1-to-1 Source-to-Test File Parity** |

### 7.2 Complete File-by-File Test Inventory (All 79 Test Classes)

#### Root (`com.fundoo.notes`)
| Test Class | Covers Source File | What It Verifies |
| :--- | :--- | :--- |
| `FundooNotesApplicationTests` | `FundooNotesApplication.java` | Full Spring Boot application context startup |
| `PasswordHashGeneratorTest` | *(utility test)* | Generates and verifies BCrypt hashes |

#### Aspect Layer (`com.fundoo.notes.aspect`)
| Test Class | Covers Source File | What It Verifies |
| :--- | :--- | :--- |
| `LoggingAspectTest` | `LoggingAspect.java` | `@Before` and `@After` service method logging advice via mocked `JoinPoint` |
| `PerformanceAspectTest` | `PerformanceAspect.java` | `@Around` execution timing, return value passthrough, and exception propagation |

#### Configuration Layer (`com.fundoo.notes.config`)
| Test Class | Covers Source File | What It Verifies |
| :--- | :--- | :--- |
| `BatchConfigTest` | `BatchConfig.java` | `ItemReader`, uppercase `ItemProcessor`, `ItemWriter`, `Step`, and `noteProcessingJob` bean wiring |
| `CacheConfigTest` | `CacheConfig.java` | `@EnableCaching` configuration presence and instantiation |
| `CorsConfigTest` | `CorsConfig.java` | Allowed origins (`localhost:5173`, `localhost:3000`), HTTP methods, headers, credentials |
| `ExcelNoteImportConfigTest` | `ExcelNoteImportConfig.java` | Apache POI `.xlsx` reading, row validation/skipping, `ItemProcessor`, `ItemWriter`, and `excelNoteImportJob` |
| `JmsConfigTest` | `JmsConfig.java` | `@EnableJms` configuration presence and instantiation |
| `ObjectMapperConfigTest` | `ObjectMapperConfig.java` | Jackson `ObjectMapper` bean creation and serialization |
| `PasswordConfigTest` | `PasswordConfig.java` | `BCryptPasswordEncoder` bean creation, hashing, and password matching |
| `RabbitMQConfigTest` | `RabbitMQConfig.java` | Durable `Queue`, `DirectExchange`, `Binding`, JSON message converter, and listener container factory |
| `RedisConfigTest` | `RedisConfig.java` | `RedisTemplate` key/value serializer configuration with `StringRedisSerializer` and JSON serializer |

#### Controller Layer (`com.fundoo.notes.controller`)
| Test Class | Covers Source File | What It Verifies |
| :--- | :--- | :--- |
| `BatchJobControllerTest` | `BatchJobController.java` | `POST /api/batch/run` job launch success and error handling |
| `ExcelImportControllerTest` | `ExcelImportController.java` | `POST /api/batch/import/notes` `.xlsx` upload, user resolution, batch execution, and temp file cleanup |
| `LabelControllerTest` | `LabelController.java` | Label CRUD (`POST`, `GET`, `PUT`, `DELETE`) and note-label assign/remove endpoints |
| `NoteControllerTest` | `NoteController.java` | Note creation (`201`), listing (`200`), pin, archive, and trash endpoints |
| `RedisControllerTest` | `RedisController.java` | Redis save/get/delete (`200`/`404`) and OTP generate/verify endpoints |
| `ReminderControllerTest` | `ReminderController.java` | Reminder create (`201`), list, reschedule, and delete endpoints |
| `UserControllerTest` | `UserController.java` | Register (`201`), login (`200`), profile, logout, verify-email, forgot-password, and reset-password endpoints |

#### Request DTO Layer (`com.fundoo.notes.dto.request`)
| Test Class | Covers Source File | What It Verifies |
| :--- | :--- | :--- |
| `ForgotPasswordRequestDtoTest` | `ForgotPasswordRequestDto.java` | Email field accessors and `@NotBlank`/`@Email` validation |
| `LabelRequestDtoTest` | `LabelRequestDto.java` | Name field accessors and `@NotBlank`/`@Size` validation |
| `LoginRequestDtoTest` | `LoginRequestDto.java` | Email/password accessors and validation constraints |
| `NoteExcelRowTest` | `NoteExcelRow.java` | Excel row title/description constructors and getters/setters |
| `NoteRequestDtoTest` | `NoteRequestDto.java` | Title/description/color accessors and title validation |
| `ReminderRequestDtoTest` | `ReminderRequestDto.java` | `noteId` and `@Future` `reminderTime` validation |
| `ReminderUpdateRequestDtoTest` | `ReminderUpdateRequestDto.java` | `@Future` `reminderTime` validation and accessors |
| `ResetPasswordRequestDtoTest` | `ResetPasswordRequestDto.java` | Email, 6-digit OTP, and `newPassword` validation constraints |
| `UserRegisterRequestDtoTest` | `UserRegisterRequestDto.java` | `firstName`, `email`, and `password` validation constraints |
| `RequestDtoValidationTest` | *(aggregate suite)* | Cross-DTO validation checks |

#### Response DTO Layer (`com.fundoo.notes.dto.response`)
| Test Class | Covers Source File | What It Verifies |
| :--- | :--- | :--- |
| `ApiErrorResponseDtoTest` | `ApiErrorResponseDto.java` | Timestamp, HTTP status, error, message, and path fields |
| `LabelResponseDtoTest` | `LabelResponseDto.java` | Label ID and name constructors/getters |
| `LoginResponseDtoTest` | `LoginResponseDto.java` | JWT token and message constructors/getters |
| `NoteResponseDtoTest` | `NoteResponseDto.java` | Note metadata, flags (`pinned`, `archived`, `trashed`), color, labels, and reminder time |
| `ReminderResponseDtoTest` | `ReminderResponseDto.java` | Reminder ID, note ID, note title, and `reminderTime` fields |
| `UserResponseDtoTest` | `UserResponseDto.java` | User ID, `firstName`, `email`, and `emailVerified` fields |
| `ResponseDtoTest` | *(aggregate suite)* | Cross-DTO response construction checks |

#### Entity Layer (`com.fundoo.notes.entity`)
| Test Class | Covers Source File | What It Verifies |
| :--- | :--- | :--- |
| `LabelTest` | `Label.java` | Label constructors, name/user fields, and many-to-many notes collection |
| `NoteTest` | `Note.java` | Note constructors, default flags (`false`), user owner, labels, and color |
| `ReminderTest` | `Reminder.java` | Reminder constructors, `reminderTime`, `note`, and `user` associations |
| `UserTest` | `User.java` | User constructors, fields, `emailVerified` state, and timestamps |

#### Event Layer (`com.fundoo.notes.event`)
| Test Class | Covers Source File | What It Verifies |
| :--- | :--- | :--- |
| `ReminderEventTest` | `ReminderEvent.java` | Reminder ID, note ID, email, title, and `reminderTime` payload fields |
| `UserRegistrationEventTest` | `UserRegistrationEvent.java` | User ID, `firstName`, and `email` registration event fields |

#### Exception Layer (`com.fundoo.notes.exception`)
| Test Class | Covers Source File | What It Verifies |
| :--- | :--- | :--- |
| `DuplicateEmailExceptionTest` | `DuplicateEmailException.java` | Runtime exception hierarchy and custom message preservation |
| `GlobalExceptionHandlerTest` | `GlobalExceptionHandler.java` | HTTP `400`, `401`, `404`, `409`, and `500` `ApiErrorResponseDto` mappings |
| `InvalidCredentialsExceptionTest` | `InvalidCredentialsException.java` | Runtime exception hierarchy and message handling |
| `NoteNotFoundExceptionTest` | `NoteNotFoundException.java` | Runtime exception hierarchy and message handling |
| `ResourceNotFoundExceptionTest` | `ResourceNotFoundException.java` | Runtime exception hierarchy and message handling |

#### Repository Layer (`com.fundoo.notes.repository`)
| Test Class | Covers Source File | What It Verifies |
| :--- | :--- | :--- |
| `LabelRepositoryTest` | `LabelRepository.java` | `@DataJpaTest`: save, user-scoped alphabetical queries, case-insensitive existence/duplicate checks |
| `NoteRepositoryTest` | `NoteRepository.java` | `@DataJpaTest`: save, `findByUserId`, active notes filtering, case-insensitive title search |
| `ReminderRepositoryTest` | `ReminderRepository.java` | `@DataJpaTest`: save, chronological user listing, `findByNoteIdAndUserId`, ownership lookup |
| `UserRepositoryTest` | `UserRepository.java` | `@DataJpaTest`: save, `findByEmail`, `existsByEmail`, uniqueness constraints |

#### Service Interface Layer (`com.fundoo.notes.service`)
| Test Class | Covers Source File | What It Verifies |
| :--- | :--- | :--- |
| `AccountServiceTest` | `AccountService.java` | Interface contract and `AccountServiceImpl` binding |
| `EmailServiceTest` | `EmailService.java` | Interface contract and `EmailServiceImpl` binding |
| `LabelServiceTest` | `LabelService.java` | Interface contract and `LabelServiceImpl` binding |
| `NoteServiceTest` | `NoteService.java` | Interface contract and `NoteServiceImpl` binding |
| `OtpServiceTest` | `OtpService.java` | Interface contract and `OtpServiceImpl` binding |
| `PasswordServiceTest` | `PasswordService.java` | Interface contract and `PasswordServiceImpl` binding |
| `RedisServiceTest` | `RedisService.java` | Interface contract and `RedisServiceImpl` binding |
| `ReminderEventPublisherTest` | `ReminderEventPublisher.java` | Interface contract and `RabbitMQReminderProducer` binding |
| `ReminderServiceTest` | `ReminderService.java` | Interface contract and `ReminderServiceImpl` binding |
| `TokenServiceTest` | `TokenService.java` | Interface contract and `JwtTokenService` binding |
| `UserRegistrationEventPublisherTest` | `UserRegistrationEventPublisher.java` | Interface contract and `JmsUserRegistrationEventPublisher` binding |
| `UserServiceTest` | `UserService.java` | Interface contract and `UserServiceImpl` binding |

#### Service Implementation Layer (`com.fundoo.notes.service.impl`)
| Test Class | Covers Source File | What It Verifies |
| :--- | :--- | :--- |
| `AccountServiceImplTest` | `AccountServiceImpl.java` | Profile lookup, Redis token blacklisting on logout, OTP forgot/reset password, email verification |
| `AuthenticatedUserResolverTest` | `AuthenticatedUserResolver.java` | Bearer header parsing, JWT validation, Redis blacklist rejection, missing user handling |
| `EmailServiceImplTest` | `EmailServiceImpl.java` | `JavaMailSender` MIME message dispatch for verification links & OTP emails + failure handling |
| `JmsUserRegistrationEventPublisherTest` | `JmsUserRegistrationEventPublisher.java` | ActiveMQ `JmsTemplate.convertAndSend` invocation with configured queue |
| `JwtTokenServiceTest` | `JwtTokenService.java` | JWT generation, subject extraction, expiration, and tampered token rejection |
| `LabelServiceImplTest` | `LabelServiceImpl.java` | Label CRUD, duplicate name rejection, note ownership checks, assign/remove label |
| `NoteServiceImplTest` | `NoteServiceImpl.java` | Note creation, user-scoped listing, pin/archive/trash toggles, ownership isolation |
| `OtpServiceImplTest` | `OtpServiceImpl.java` | 6-digit OTP generation, Redis TTL storage, verification success/mismatch/expiry |
| `PasswordServiceImplTest` | `PasswordServiceImpl.java` | BCrypt password encoding and match verification |
| `RabbitMQReminderConsumerTest` | `RabbitMQReminderConsumer.java` | Consumption and processing of incoming `ReminderEvent` messages |
| `RabbitMQReminderProducerTest` | `RabbitMQReminderProducer.java` | `RabbitTemplate.convertAndSend` with configured exchange and routing key |
| `RedisServiceImplTest` | `RedisServiceImpl.java` | Redis save with TTL, retrieve, delete, and existence checks |
| `ReminderServiceImplTest` | `ReminderServiceImpl.java` | Reminder creation, rescheduling, update, deletion, RabbitMQ publishing, ownership checks |
| `UserRegistrationEventConsumerTest` | `UserRegistrationEventConsumer.java` | Verification token creation and SMTP email trigger upon JMS registration event |
| `UserServiceImplTest` | `UserServiceImpl.java` | User registration, duplicate email rejection, JMS publish, login credential validation |

---

## 8. REST API Reference

Base URL: `http://localhost:8080`
Protected endpoints require: `Authorization: Bearer <jwt_token>`

### Users & Authentication (`/api/users`)

| Method | Endpoint | Auth | Description |
| :--- | :--- | :---: | :--- |
| `POST` | `/api/users/register` | No | Register a new user (`firstName`, `email`, `password`). Returns `201 Created` (`UserResponseDto`) and publishes ActiveMQ verification event. |
| `POST` | `/api/users/login` | No | Authenticate a verified user (`email`, `password`). Returns `200 OK` (`LoginResponseDto` with JWT). |
| `GET` | `/api/users/verify-email?token=<jwt>` | No | Verify a user's email address using the emailed verification token. |
| `GET` | `/api/users/me` | Yes | Return the authenticated user's profile (`UserResponseDto`). |
| `POST` | `/api/users/logout` | Yes | Blacklist the active JWT in Redis (`BLACKLIST:<jwt>`). |
| `POST` | `/api/users/forgot-password` | No | Generate a 6-digit OTP in Redis and email it via SMTP (`email`). |
| `POST` | `/api/users/reset-password` | No | Verify the 6-digit OTP and reset the password (`email`, `otp`, `newPassword`). |

### Notes (`/api/notes`)

| Method | Endpoint | Auth | Description |
| :--- | :--- | :---: | :--- |
| `POST` | `/api/notes` | Yes | Create a new note (`title`, `description`, optional `color`). Returns `201 Created`. |
| `GET` | `/api/notes` | Yes | Retrieve all notes belonging to the authenticated user (cached under `"notes"`). |
| `GET` | `/api/notes/{noteId}` | Yes | Retrieve a single note owned by the user. |
| `PUT` | `/api/notes/{noteId}` | Yes | Update title, description, and colour of a note. |
| `PATCH` | `/api/notes/{noteId}/pin` | Yes | Toggle the `pinned` state of a note. |
| `PATCH` | `/api/notes/{noteId}/archive` | Yes | Toggle the `archived` state of a note. |
| `PATCH` | `/api/notes/{noteId}/trash` | Yes | Toggle the `trashed` state of a note (move to trash / restore). |
| `DELETE` | `/api/notes/{noteId}` | Yes | Permanently delete a trashed note. |

### Labels (`/api/labels`)

| Method | Endpoint | Auth | Description |
| :--- | :--- | :---: | :--- |
| `POST` | `/api/labels` | Yes | Create a new user-owned label (`name`). Returns `201 Created`. |
| `GET` | `/api/labels` | Yes | List all labels for the authenticated user ordered alphabetically. |
| `PUT` | `/api/labels/{labelId}` | Yes | Rename an existing label (`name`). |
| `DELETE` | `/api/labels/{labelId}` | Yes | Detach the label from all user notes and delete it. |
| `POST` | `/api/labels/{labelId}/notes/{noteId}` | Yes | Assign a label to a note. |
| `DELETE` | `/api/labels/{labelId}/notes/{noteId}` | Yes | Remove a label from a note. |

### Reminders (`/api/reminders`)

| Method | Endpoint | Auth | Description |
| :--- | :--- | :---: | :--- |
| `POST` | `/api/reminders` | Yes | Create or reschedule a reminder (`noteId`, future `reminderTime`) and publish a `ReminderEvent` to RabbitMQ. Returns `201 Created`. |
| `GET` | `/api/reminders` | Yes | List all reminders for the authenticated user sorted chronologically. |
| `PUT` | `/api/reminders/{reminderId}` | Yes | Update a reminder's scheduled `reminderTime` and publish an updated `ReminderEvent`. |
| `DELETE` | `/api/reminders/{reminderId}` | Yes | Delete a scheduled reminder. |

### Redis & OTP Utilities (`/api/redis`)

| Method | Endpoint | Auth | Description |
| :--- | :--- | :---: | :--- |
| `POST` | `/api/redis/save?key=&value=` | No | Store a key-value pair in Redis with a 10-minute TTL. |
| `GET` | `/api/redis/get/{key}` | No | Retrieve a value by key (`404 Not Found` if absent). |
| `DELETE` | `/api/redis/delete/{key}` | No | Delete a key from Redis. |
| `POST` | `/api/redis/otp/generate?email=` | No | Generate and cache a 6-digit OTP for an email. |
| `POST` | `/api/redis/otp/verify?email=&otp=` | No | Verify and consume a cached OTP. |

### Batch Processing & Excel Import (`/api/batch`)

| Method | Endpoint | Auth | Description |
| :--- | :--- | :---: | :--- |
| `POST` | `/api/batch/run` | No | Launch the `noteProcessingJob` Spring Batch job. |
| `POST` | `/api/batch/import/notes` | Yes | Upload a multipart `.xlsx` file (`file` field) to run `excelNoteImportJob` and bulk-import notes for the authenticated user. |

---

## 9. Prerequisites & Setup Instructions

### 1. Required Services & Tools
- **JDK 21** (verify with `java -version`)
- **MySQL 8+** running on `localhost:3306`
- **Redis** running on `localhost:6379`
- **Apache ActiveMQ** running on `tcp://localhost:61616`
- **RabbitMQ** running on `localhost:5672`
- **Gmail SMTP** credentials (App Password) for real-time verification & OTP emails

### 2. Clone & Switch to `develop`
```bash
git clone https://github.com/ashishsrivastava1712/fundoo-backend.git
cd fundoo-backend
git checkout develop
```

### 3. Create the MySQL Database
```sql
CREATE DATABASE IF NOT EXISTS fundoo_notes;
```
Hibernate (`spring.jpa.hibernate.ddl-auto=update`) and Spring Batch (`spring.batch.jdbc.initialize-schema=always`) automatically manage schema creation on startup.

### 4. Configure `application.properties` / Environment Variables

| Property | Env Variable | Default / Example |
| :--- | :--- | :--- |
| `spring.datasource.url` | — | `jdbc:mysql://localhost:3306/fundoo_notes` |
| `spring.datasource.username` | — | `<YOUR_MYSQL_USER>` |
| `spring.datasource.password` | — | `<YOUR_MYSQL_PASSWORD>` |
| `app.jwt.secret` | `JWT_SECRET` | Base64-encoded 256-bit key |
| `app.jwt.expiration-ms` | — | `86400000` (24 hours) |
| `spring.mail.username` | `SPRING_MAIL_USERNAME` | `<YOUR_GMAIL_ADDRESS>` |
| `spring.mail.password` | `SPRING_MAIL_PASSWORD` | `<YOUR_GMAIL_APP_PASSWORD>` |
| `app.frontend.url` | — | `http://localhost:5173` |
| `spring.activemq.broker-url` | — | `tcp://localhost:61616` |
| `spring.rabbitmq.host` / `port` | — | `localhost` / `5672` |
| `spring.data.redis.host` / `port` | — | `localhost` / `6379` |

---

## 10. Execution Steps

Start the Spring Boot server using the included Maven Wrapper:

```bash
# Windows (PowerShell / CMD)
.\mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

Or build an executable JAR and run it:

```bash
./mvnw clean package -DskipTests
java -jar target/fundoo-notes-0.0.1-SNAPSHOT.jar
```

The API listens on **`http://localhost:8080`** (health check: `http://localhost:8080/actuator/health`).

---

## How to Clone, Set Up & Run (For Other Users)

Anyone cloning this repository onto a new machine (reviewers, teammates, or contributors) can get up and running in a few minutes:

### 1. Check Prerequisites
- **Git** (`git --version`)
- **JDK 21 LTS** (`java -version`)
- **MySQL 8.0+** (`localhost:3306`), **Redis** (`localhost:6379`), **ActiveMQ** (`localhost:61616`), **RabbitMQ** (`localhost:5672`)
- *(All 263 pure unit tests run offline without MySQL/Redis/brokers; Maven Wrapper `./mvnw` / `.\mvnw.cmd` is included.)*

### 2. Clone the Repository
```bash
# Option A: HTTPS (recommended for quick cloning)
git clone https://github.com/ashishsrivastava1712/fundoo-backend.git
cd fundoo-backend

# Option B: SSH (if you have GitHub SSH keys configured)
git clone git@github.com:ashishsrivastava1712/fundoo-backend.git
cd fundoo-backend
```
*(If you plan to submit changes via Pull Request, click **Fork** on GitHub first and clone your forked repository URL instead.)*

### 3. Switch to the Code Branch (`develop`)
> **Important:** The default `main` branch contains only the project documentation (`README.md`). All application source code and automated tests live on the **`develop`** branch.

```bash
git fetch --all
git checkout develop
```

### 4. Configure Your Local Machine
1. Create the MySQL database on your machine:
   ```sql
   CREATE DATABASE IF NOT EXISTS fundoo_notes;
   ```
2. Update your local MySQL credentials in `src/main/resources/application.properties` and set environment variables for **your own** JWT secret & Gmail SMTP App Password:
   ```powershell
   # Windows PowerShell
   $env:JWT_SECRET = "<YOUR_BASE64_256BIT_SECRET>"
   $env:SPRING_MAIL_USERNAME = "<YOUR_GMAIL_ADDRESS>"
   $env:SPRING_MAIL_PASSWORD = "<YOUR_GMAIL_APP_PASSWORD>"
   ```
   ```bash
   # macOS / Linux
   export JWT_SECRET="<YOUR_BASE64_256BIT_SECRET>"
   export SPRING_MAIL_USERNAME="<YOUR_GMAIL_ADDRESS>"
   export SPRING_MAIL_PASSWORD="<YOUR_GMAIL_APP_PASSWORD>"
   ```
   *(Never commit your real passwords or secrets to Git.)*

### 5. Run Tests & Start the Application
```bash
# 1. Run all 263 offline unit tests (no DB or brokers required)
# Windows PowerShell
.\mvnw.cmd test "-Dtest=!FundooNotesApplicationTests,!*RepositoryTest"
# macOS / Linux
./mvnw test -Dtest='!FundooNotesApplicationTests,!*RepositoryTest'

# 2. Start the Spring Boot backend on http://localhost:8080
# Windows
.\mvnw.cmd spring-boot:run
# macOS / Linux
./mvnw spring-boot:run
```
**IDE Setup (IntelliJ IDEA / Eclipse / VS Code):** Import as a Maven project (`pom.xml`), select JDK 21, configure environment variables in Run Configurations, and run `com.fundoo.notes.FundooNotesApplication`.

**Verify:** `curl http://localhost:8080/actuator/health` → `{"status":"UP"}`. Then clone and start the companion frontend (`https://github.com/ashishsrivastava1712/fundoo-frontend`) on `http://localhost:5173`.

### 6. Common First-Time Setup Tips
- **Don't see `src/` after cloning?** Run `git checkout develop` — you are still on the documentation-only `main` branch.
- **Port conflict (`8080` or `5173` already in use)?** Stop the process occupying the port or override the port locally before starting.
- **Permission error on `./mvnw` (macOS/Linux)?** Run `chmod +x mvnw` once before executing `./mvnw`.

---

## How to Start the Application

Quick-start checklist to launch **Fundoo Notes Backend** from scratch:

### Step 1: Clone & Switch to `develop`
```bash
git clone https://github.com/ashishsrivastava1712/fundoo-backend.git
cd fundoo-backend
git checkout develop
```

### Step 2: Start Required Backing Services
Make sure the following local services are running before launching Spring Boot:
1. **MySQL 8+** (`localhost:3306`) with database `fundoo_notes` created (`CREATE DATABASE IF NOT EXISTS fundoo_notes;`)
2. **Redis** (`localhost:6379`)
3. **Apache ActiveMQ** (`tcp://localhost:61616`)
4. **RabbitMQ** (`localhost:5672`)

### Step 3: Configure Credentials (Optional Environment Overrides)
```powershell
# Windows PowerShell
$env:JWT_SECRET = "<BASE64_256BIT_SECRET>"
$env:SPRING_MAIL_USERNAME = "<YOUR_GMAIL_ADDRESS>"
$env:SPRING_MAIL_PASSWORD = "<YOUR_GMAIL_APP_PASSWORD>"
```

### Step 4: Start the Spring Boot Server
**Option A — Maven Wrapper (Recommended):**
```bash
# Windows
.\mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

**Option B — Executable JAR:**
```bash
./mvnw clean package -DskipTests
java -jar target/fundoo-notes-0.0.1-SNAPSHOT.jar
```

**Option C — Docker:**
```bash
docker build -t fundoo-backend .
docker run -p 8080:8080 fundoo-backend
```

**Option D — IntelliJ IDEA:**
Run `src/main/java/com/fundoo/notes/FundooNotesApplication.java`.

### Step 5: Verify the Backend is Running
```bash
curl http://localhost:8080/actuator/health
# Expected response: {"status":"UP"}
```
Once running on **`http://localhost:8080`**, start `fundoo-frontend` on **`http://localhost:5173`** (see [Section 5](#5-how-to-connect-backend-to-frontend)).

---

## 11. Testing Instructions

### Run the Complete Test Suite (All 79 Test Classes)
Requires MySQL, Redis, ActiveMQ, and RabbitMQ running for `@SpringBootTest` / `@DataJpaTest`:
```bash
# Windows
.\mvnw.cmd test

# macOS / Linux
./mvnw test
```

### Run All Pure Unit Tests Offline (74 Test Classes / 263 Tests — No DB/Broker Required)
```bash
# Windows PowerShell
.\mvnw.cmd test "-Dtest=!FundooNotesApplicationTests,!*RepositoryTest"

# macOS / Linux
./mvnw test -Dtest='!FundooNotesApplicationTests,!*RepositoryTest'
```

### Run Tests for a Specific Package
```bash
# Controllers only
./mvnw test -Dtest="com.fundoo.notes.controller.*Test"

# Service implementations only
./mvnw test -Dtest="com.fundoo.notes.service.impl.*Test"

# DTOs only
./mvnw test -Dtest="com.fundoo.notes.dto.**.*Test"

# JPA Repository integration tests (requires MySQL)
./mvnw test -Dtest="*RepositoryTest"
```

---

## 12. Author

**Ashish Srivastava**
- GitHub: https://github.com/ashishsrivastava1712
- Backend Repo: https://github.com/ashishsrivastava1712/fundoo-backend
- Companion Frontend Repo: https://github.com/ashishsrivastava1712/fundoo-frontend
