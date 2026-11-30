# PathPilot — AI-Powered Career Development & Productivity Platform

> **Track . Learn . Grow** — A full-stack personal career execution workspace built with **Java 17+**, **Spring Boot 4.2.0**, **MySQL 8.0**, **Flyway**, **React 18.3.1**, **Vite 7.3.8**, and **Tailwind CSS 3.4.17**.

---

## Table of Contents

- [1. Project Overview](#1-project-overview)
- [2. Complete Technology Stack](#2-complete-technology-stack)
- [3. Complete Application Architecture](#3-complete-application-architecture)
- [4. Layer-by-Layer Architecture](#4-layer-by-layer-architecture)
- [5. Complete Request Flows (Step-by-Step)](#5-complete-request-flows-step-by-step)
- [6. Backend Directory Structure](#6-backend-directory-structure)
- [7. Frontend Directory Structure](#7-frontend-directory-structure)
- [8. Database Architecture & Flyway Migrations](#8-database-architecture--flyway-migrations)
- [9. API Architecture & Endpoint Reference](#9-api-architecture--endpoint-reference)
- [10. Authentication & Security Architecture](#10-authentication--security-architecture)
- [11. AI Agent Architecture](#11-ai-agent-architecture)
- [12. External Integrations](#12-external-integrations)
- [13. Complete Feature Guide](#13-complete-feature-guide)
- [14. Windows Installation & Local Development](#14-windows-installation--local-development)
- [15. Running the Application (3-Terminal Guide)](#15-running-the-application-3-terminal-guide)
- [16. Testing Guide](#16-testing-guide)
- [17. Docker & Container Infrastructure](#17-docker--container-infrastructure)
- [18. Deployment Architecture](#18-deployment-architecture)
- [19. Current Status, Completion Scorecard & Roadmap](#19-current-status-completion-scorecard--roadmap)
- [20. Future PathPilot Vision](#20-future-pathpilot-vision)
- [21. License](#21-license)

---

## 1. Project Overview

### What Is PathPilot?
**PathPilot** is an AI-assisted, multi-user career development and execution platform. Instead of scattering your daily study checklist, coding practice, GitHub commits, portfolio project milestones, and job applications across five unrelated tools, PathPilot brings them into one unified, database-backed workspace.

### What Problem Does It Solve?
Software engineering students, fresh graduates, and developers preparing for jobs usually struggle with three issues:
1. **Fragmented Tracking:** Daily to-do apps, LeetCode spreadsheets, GitHub's contribution graph, project notes, and job-application trackers do not talk to each other.
2. **Dishonest Metrics:** Many productivity trackers inflate streaks or count moving a task to tomorrow as a failure. PathPilot computes every percentage through one pure calculation engine ([`ProgressCalculator.java`](backend/src/main/java/com/pathpilot/progress/ProgressCalculator.java)), labels every metric with its origin (`MANUAL`, `IMPORTED`, `CALCULATED`, `AI`, `RULE`, or `DEMO`), and distinguishes unrecorded days from confirmed rest days.
3. **Unsafe AI Assistants:** Generic chatbots hallucinate progress numbers or silently modify user data. PathPilot's AI reads only the authenticated user's saved records, validates numbers against saved snapshots, falls back deterministically when no API key is configured, and places task suggestions in an **Approval Inbox** so nothing enters the planner without explicit human approval.

### Who Is It Designed For?
- **Students & Fresh Graduates** building technical readiness (Java, Spring Boot, SQL, React, DSA) while applying for engineering roles.
- **Software Developers** tracking portfolio projects, coding consistency, and interview preparation in one place.

### How Is PathPilot Different from a Basic To-Do App?
A basic CRUD to-do app only stores isolated checkboxes. In PathPilot:
- Tasks, learning logs, coding sessions, GitHub events, project work logs, and job applications feed into shared weekly/monthly progress views and reproducible SHA-256-hashed **Monthly Reports** (`monthly_reports`).
- A **bounded tool-calling AI agent** (`AgentService`) inspects your overdue tasks, recorded activity, progress rates, and job descriptions before proposing actionable tasks for approval.

### Current Status & Future Direction
- **Current Status:** Application code is implemented across `15` Spring Boot REST controllers, `21` Flyway-managed MySQL table definitions (`V1`–`V12`), and `10` React routes. Automated unit/MockMvc tests (`101/101` backend, `10/10` frontend) and production Vite/Maven builds pass. **Live MySQL 8 runtime verification, live browser E2E verification, live Gemini/GitHub API checks, and cloud deployment remain pending** (see [Section 19](#19-current-status-completion-scorecard--roadmap) and [`docs/audit.md`](docs/audit.md)).
- **Future Direction:** Evolve into a persistent multi-turn AI career companion with expanded read tools, persistent conversation memory (`ai_conversations`), cloud object storage for uploads, and personalized career/learning intelligence.

---

## 2. Complete Technology Stack

All versions below are verified directly against [`backend/pom.xml`](backend/pom.xml), [`frontend/package.json`](frontend/package.json), [`frontend/package-lock.json`](frontend/package-lock.json), and Docker/CI configs.

### Frontend Stack

| Technology | Version | Purpose | Where Used |
| --- | --- | --- | --- |
| **JavaScript (ES Modules)** | ES2022+ (`"type": "module"`) | Primary frontend language | [`frontend/src/`](frontend/src/) |
| **React & React DOM** | `^18.3.1` | Component UI library & SPA rendering | [`frontend/src/App.jsx`](frontend/src/App.jsx), [`frontend/src/main.jsx`](frontend/src/main.jsx) |
| **Vite** | `7.3.8` (`@vitejs/plugin-react ^4.3.4`) | Fast dev server (`5173`) & production bundler | [`frontend/vite.config.js`](frontend/vite.config.js) |
| **React Router DOM** | `^7.1.1` | Client-side routing, URL params, lazy route guards | [`frontend/src/App.jsx`](frontend/src/App.jsx), [`frontend/src/components/RouteGuards.jsx`](frontend/src/components/RouteGuards.jsx) |
| **Tailwind CSS** | `^3.4.17` (`autoprefixer ^10.4.20`, `postcss ^8.4.49`) | Utility-first styling wired to central CSS tokens | [`frontend/tailwind.config.js`](frontend/tailwind.config.js), [`frontend/src/theme/tokens.css`](frontend/src/theme/tokens.css) |
| **React Context + Hooks** | Built-in (`AuthContext`, `useState`, `useEffect`) | Auth state & custom event hooks (`useAiInbox`, `useReminders`) | [`frontend/src/context/AuthContext.jsx`](frontend/src/context/AuthContext.jsx), [`frontend/src/hooks/`](frontend/src/hooks/) |
| **Browser `fetch` Wrapper** | Native Fetch API | Cookie-authenticated REST API client & multipart uploads | [`frontend/src/api/client.js`](frontend/src/api/client.js) |
| **Recharts** | `^2.15.0` | Coding activity & monthly report charts | [`frontend/src/components/coding/ActivitySummarySection.jsx`](frontend/src/components/coding/ActivitySummarySection.jsx) |
| **`date-fns`** | `^4.1.0` | Calendar grids, date parsing, month navigation | [`frontend/src/pages/DailyPlannerPage.jsx`](frontend/src/pages/DailyPlannerPage.jsx), [`frontend/src/pages/MonthlyPlannerPage.jsx`](frontend/src/pages/MonthlyPlannerPage.jsx) |
| **Inline Accessible SVGs** | Custom SVG components | Icons, mountain illustration, progress rings | [`frontend/src/components/BrandMark.jsx`](frontend/src/components/BrandMark.jsx), [`frontend/src/components/ProgressRing.jsx`](frontend/src/components/ProgressRing.jsx) |
| **Vitest & React Testing Library** | `vitest ^5.1.2`, `@testing-library/react ^16.3.3`, `jsdom ^29.1.1` | Component, modal, validation & search palette tests | [`frontend/src/test/`](frontend/src/test/) |

*Note: Frontend ESLint linting (`PP-009`) and Playwright browser E2E (`PP-010`) are planned on the roadmap and not yet configured.*

### Backend Stack

| Technology | Version | Purpose | Where Used |
| --- | --- | --- | --- |
| **Java** | `17` target (`24.0.2` verified locally) | Backend language & `record` DTOs | [`backend/pom.xml`](backend/pom.xml) |
| **Spring Boot** | `4.2.0` (`spring-boot-starter-parent`) | Application runtime, DI, configuration | [`backend/pom.xml`](backend/pom.xml), [`PathPilotApplication.java`](backend/src/main/java/com/pathpilot/PathPilotApplication.java) |
| **Spring Web MVC** | Spring Boot `4.2.0` (`spring-boot-starter-webmvc`) | 15 `@RestController` endpoints & `GlobalExceptionHandler` | `backend/src/main/java/com/pathpilot/*/*Controller.java` |
| **Spring Security** | Spring Boot `4.2.0` (`spring-boot-starter-security`) | Stateless filter chain, CORS, security headers, BCrypt | [`SecurityConfig.java`](backend/src/main/java/com/pathpilot/config/SecurityConfig.java) |
| **Custom HS256 JWT + `HttpOnly` Cookies** | Built with `javax.crypto.Mac` (`HmacSHA256`) | Stateless authentication without `localStorage` | [`JwtService.java`](backend/src/main/java/com/pathpilot/security/JwtService.java), [`JwtAuthenticationFilter.java`](backend/src/main/java/com/pathpilot/security/JwtAuthenticationFilter.java) |
| **Bean Validation** | Jakarta Validation (`spring-boot-starter-validation`) | Request DTO validation (`@NotBlank`, `@Valid`, etc.) | `*/dto/*.java`, `*Controller.java` |
| **Spring Data JPA / Hibernate** | Spring Boot `4.2.0` (`spring-boot-starter-data-jpa`) | ORM mapping, repositories, `ddl-auto: validate` | `com.pathpilot.*.*Repository.java` |
| **Spring Scheduling** | Built-in (`@EnableScheduling`, `@Scheduled`) | Twice-daily GitHub sync & hourly month-end report closing | [`GitHubSyncScheduler.java`](backend/src/main/java/com/pathpilot/github/GitHubSyncScheduler.java), [`MonthEndReportScheduler.java`](backend/src/main/java/com/pathpilot/report/MonthEndReportScheduler.java) |
| **Java `HttpClient`** | `java.net.http.HttpClient` | Server-side REST calls to Gemini & GitHub APIs | [`GeminiLlmClient.java`](backend/src/main/java/com/pathpilot/ai/GeminiLlmClient.java), [`GitHubClient.java`](backend/src/main/java/com/pathpilot/github/GitHubClient.java) |
| **AES-256-GCM Encryption** | `javax.crypto.Cipher` (`AES/GCM/NoPadding`) | Encrypts optional GitHub PATs at rest | [`TokenEncryptionService.java`](backend/src/main/java/com/pathpilot/security/TokenEncryptionService.java) |
| **Sliding-Window Rate Limiter** | Custom `SlidingWindowRateLimiter` | IP limits on `/api/auth/*` & user limits on `/api/ai/**` | [`SlidingWindowRateLimiter.java`](backend/src/main/java/com/pathpilot/common/SlidingWindowRateLimiter.java) |
| **In-Memory AI Cache** | `ConcurrentHashMap` TTL cache (`AiCacheService`) | Caches daily recommendations & monthly AI summaries | [`AiCacheService.java`](backend/src/main/java/com/pathpilot/ai/AiCacheService.java) |
| **Spring Actuator & SpringDoc OpenAPI** | `4.2.0` / `3.2.1` | `/actuator/health` & local-only Swagger UI (`/swagger-ui.html`) | [`OpenApiConfig.java`](backend/src/main/java/com/pathpilot/config/OpenApiConfig.java) |
| **JUnit 5, Mockito, Spring Security Test, JaCoCo** | Spring Boot Test + JaCoCo `0.8.13` | 33 test suites, MockMvc security/isolation tests & coverage | [`backend/src/test/java/`](backend/src/test/java/) |

### Database Stack

| Technology | Version | Purpose | Where Used |
| --- | --- | --- | --- |
| **MySQL & `mysql-connector-j`** | MySQL `8.0` target | Primary relational store (`21` InnoDB `utf8mb4` tables) | [`application-local.yml`](backend/src/main/resources/application-local.yml), [`application-prod.yml`](backend/src/main/resources/application-prod.yml) |
| **Flyway (`flyway-mysql`)** | Spring Boot `4.2.0` managed | Versioned SQL schema migrations (`V1`–`V12`) | [`backend/src/main/resources/db/migration/`](backend/src/main/resources/db/migration/) |
| **HikariCP** | Spring Boot managed | JDBC connection pool (`max=5` in prod) | [`application-prod.yml`](backend/src/main/resources/application-prod.yml) |

### AI Stack

| Technology | Version / Config | Purpose | Where Used |
| --- | --- | --- | --- |
| **Google Gemini REST API** | `gemini-3.5-flash-lite` (default, optional) | Structured JSON generation & tool-selection loop | [`GeminiLlmClient.java`](backend/src/main/java/com/pathpilot/ai/GeminiLlmClient.java) |
| **Swappable `LlmClient` + `AiStructuredExecutor`** | Custom Java abstraction | Native JSON schema, 1 corrective retry, deterministic fallbacks | [`LlmClient.java`](backend/src/main/java/com/pathpilot/ai/LlmClient.java), [`AiStructuredExecutor.java`](backend/src/main/java/com/pathpilot/ai/AiStructuredExecutor.java) |
| **Bounded Agent & Grounding Engines** | Max `4` steps, `5` read/propose tools | Grounded JD gap check, numeric report verification, proposal-only tasks | [`AgentService.java`](backend/src/main/java/com/pathpilot/ai/AgentService.java), [`AgentToolRegistry.java`](backend/src/main/java/com/pathpilot/ai/AgentToolRegistry.java), [`MonthlySummaryGrounder.java`](backend/src/main/java/com/pathpilot/ai/MonthlySummaryGrounder.java) |
| **Deterministic Rule Fallbacks** | `RuleRecommendationEngine`, `RuleJdAnalyzer` | Full offline functionality when `LLM_API_KEY` is blank | [`RuleRecommendationEngine.java`](backend/src/main/java/com/pathpilot/ai/RuleRecommendationEngine.java), [`RuleJdAnalyzer.java`](backend/src/main/java/com/pathpilot/ai/RuleJdAnalyzer.java) |

### DevOps & Infrastructure Stack

| Technology | Version / Config | Purpose | Where Used |
| --- | --- | --- | --- |
| **Git & GitHub Actions** | `.github/workflows/ci.yml` | Version control & CI (`mvn -B test`, `npm test`, `npm run build`) | [`.github/workflows/ci.yml`](.github/workflows/ci.yml) |
| **Docker & Docker Compose** | Multi-stage Temurin `17` + Node `22` / Nginx `1.27` | Local MySQL + Backend containers & production packaging | [`docker-compose.yml`](docker-compose.yml), [`backend/Dockerfile`](backend/Dockerfile), [`frontend/Dockerfile`](frontend/Dockerfile) |
| **Cloud Deployment Blueprints** | Prepared (not yet deployed) | Render Docker (backend), Vercel/Netlify (frontend), TiDB Cloud (DB) | [`render.yaml`](render.yaml), [`frontend/vercel.json`](frontend/vercel.json), [`frontend/public/_redirects`](frontend/public/_redirects) |

---

## 3. Complete Application Architecture

```mermaid
flowchart LR
  User["User in Browser"] --> FE

  subgraph FE["React 18 SPA (Vite 7 + Tailwind CSS)"]
    Router["React Router v7 + RouteGuards"] --> Pages["Pages & Modals<br/>(Dashboard, Planners, Coding, Projects/Jobs, Reports, Settings)"]
    Pages --> State["AuthContext + Custom Hooks<br/>(useAiInbox, useReminders)"]
    State --> Client["api/client.js<br/>(fetch + credentials: 'include')"]
  end

  Client -->|"HTTP/JSON + HttpOnly JWT Cookie<br/>+ Multipart Uploads"| Filters

  subgraph BE["Spring Boot 4.2.0 Backend (Java 17+)"]
    subgraph Filters["Cross-Cutting Security Filter Chain"]
      F1["AuthRateLimitFilter<br/>(IP limit on /api/auth/*)"] --> F2["JwtAuthenticationFilter<br/>(Verify HS256 cookie -> SecurityContext)"]
      F2 --> F3["DemoReadOnlyFilter<br/>(Block DEMO mutations -> 403)"]
      F3 --> F4["AiRateLimitFilter<br/>(User limit on /api/ai/**)"]
    end

    Filters --> Ctrl["15 REST Controllers<br/>(@Valid DTOs + CurrentUser.id())"]
    Ctrl --> Svc["Service Layer & ProgressCalculator"]
    Svc --> Repo["Spring Data JPA Repositories<br/>(Strict user_id filtering)"]
    Svc --> Media["ProjectMediaStorageService<br/>(Local disk outside web root)"]
    Svc --> AI["AI Layer<br/>(AgentService, AiStructuredExecutor, Rule Engines)"]
    Svc --> GH["GitHubClient<br/>(REST v2022-11-28 + ETag)"]
  end

  Repo -->|"Hibernate validate + Flyway V1-V12"| MySQL[("MySQL 8.0<br/>(21 tables, UTC timestamps)")]
  AI -->|"HTTPS JSON (x-goog-api-key)"| Gemini["Google Gemini API (Optional)"]
  GH -->|"HTTPS JSON + Optional AES-GCM PAT"| GitHub["GitHub REST API"]
```

### Plain-English Explanation of the Diagram
1. **Browser & React App**: You interact with pages rendered by React. `AuthContext` remembers whether you are signed in (by asking `GET /api/auth/me` on startup), and `api/client.js` sends HTTP requests to the backend with `credentials: 'include'` so your browser automatically attaches your `HttpOnly` login cookie.
2. **Spring Security Filter Chain**: Before any request reaches business code, four security filters check it in order: IP rate limit (login/register), JWT cookie verification, read-only demo protection, and per-user AI rate limit.
3. **Controllers, Services & Calculation Engine**: The matching REST controller validates the incoming JSON (`@Valid`), reads your `userId` strictly from the verified cookie (`CurrentUser.id()`), and calls a service. All progress percentages come from `ProgressCalculator`.
4. **Database & External Clients**: JPA repositories read and write MySQL 8 tables verified by Flyway migrations `V1`–`V12`. Optional integrations call GitHub's REST API or Google Gemini's REST API **from the Java server only** (never from React), and screenshot uploads go to a validated disk directory outside the web root.

---

## 4. Layer-by-Layer Architecture

PathPilot does not force artificial layers; below are the **actual layers present in the codebase**.

### Frontend Architecture (6 Actual Layers)

| Layer | Responsibility | Key Files | If This Layer Were Missing |
| --- | --- | --- | --- |
| **1. Theme & Design Tokens** | Centralizes colors, radii, spacing, contrast tokens, and print styles | [`tokens.css`](frontend/src/theme/tokens.css), [`index.css`](frontend/src/index.css), [`tailwind.config.js`](frontend/tailwind.config.js) | Colors and contrast would drift across pages and break accessibility |
| **2. Routing & Auth Guarding** | Lazy-loads pages, redirects unauthenticated users to `/login`, protects `/app/*` | [`App.jsx`](frontend/src/App.jsx), [`RouteGuards.jsx`](frontend/src/components/RouteGuards.jsx), [`AppShell.jsx`](frontend/src/layouts/AppShell.jsx) | Anyone could open internal screens or lose shared Sidebar/TopBar layout |
| **3. Pages & Feature Sections** | Coordinates screen-level data loading, filters, and user workflows | `frontend/src/pages/*.jsx`, `components/jobs/`, `components/projects/`, `components/coding/` | Users would have no structured workflows |
| **4. Reusable UI & Modals** | Renders consistent cards, rings, charts, command palette, AI modals, toasts | `Card.jsx`, `ProgressRing.jsx`, `CommandPalette.jsx`, `Modal.jsx`, `ai/*.jsx` | Every page would duplicate modal accessibility, skeletons, and error banners |
| **5. State & Event Hooks** | Holds authenticated user (`AuthContext`) and syncs AI Inbox & reminder timers across components | [`AuthContext.jsx`](frontend/src/context/AuthContext.jsx), [`useAiInbox.js`](frontend/src/hooks/useAiInbox.js), [`useReminders.js`](frontend/src/hooks/useReminders.js) | Approving an AI proposal or toggling a task would not update TopBar counts |
| **6. API Client & Client Utilities** | Sends `fetch` requests (`credentials: 'include'`), parses `ApiError`, validates URLs/forms | [`client.js`](frontend/src/api/client.js), `utils/authValidation.js`, `utils/urlValidation.js` | Every component would hardcode `VITE_API_URL` and parse errors inconsistently |

### Backend Architecture (7 Core Layers + 2 Cross-Cutting Concerns)

| Layer / Concern | Responsibility | Technologies / Files | If It Were Missing |
| --- | --- | --- | --- |
| **1. Cross-Cutting Security & Error Handling** | Rate limiting, JWT cookie auth, demo read-only protection, security headers, uniform JSON errors | `SecurityConfig.java`, `*Filter.java`, `GlobalExceptionHandler.java` | Endpoints would be unprotected and stack traces would leak on bad inputs |
| **2. Cross-Cutting Validation** | Enforces field constraints (`@Valid`, `@NotBlank`) and safe URLs/dates before logic runs | `jakarta.validation`, DTO records, `UrlValidationUtil.java` | Corrupt or dangerous data could enter services and database columns |
| **3. REST Controller Layer** | Maps HTTP verbs/paths, binds DTOs, injects `CurrentUser.id()`, sets HTTP status/cookies | `15` `*Controller.java` classes | Browser would have no HTTP API to call |
| **4. Request/Response DTO Layer** | Immutable Java `record` contracts separating API shapes from database entities | `*/dto/*.java` | Internal JPA entities (e.g., `passwordHash`, `encryptedToken`) could leak |
| **5. Service & Domain Logic Layer** | Executes business rules, `ProgressCalculator`, transaction boundaries, `record_history` audits | `*Service.java`, `ProgressCalculator.java` | Controllers would become bloated and math would diverge across screens |
| **6. Repository & Entity Layer** | Maps 21 JPA `@Entity` classes to tables and executes user-scoped Spring Data queries | `com.pathpilot.*.*Repository.java`, entity classes | Services would have to write raw JDBC boilerplate everywhere |
| **7. Database & Migration Layer** | Versioned SQL schema creation, indexes, foreign keys, UTC timestamps | MySQL `8.0`, Flyway `V1`–`V12` | Schema changes would break across machines without repeatable history |
| **8. External Integration & Storage Layer** | Server-side GitHub/Gemini HTTP calls, AES-GCM encryption, safe disk image storage | `GeminiLlmClient`, `GitHubClient`, `TokenEncryptionService`, `ProjectMediaStorageService` | API keys would leak to the browser or files would lack magic-byte validation |
| **9. Configuration & Scheduling Layer** | Typed `@ConfigurationProperties`, OpenAPI docs, scheduled GitHub & month-end jobs | `AppProperties.java`, `OpenApiConfig.java`, `*Scheduler.java` | Magic config strings would scatter and scheduled jobs wouldn't run |

### AI Architecture Layers (Current vs. Planned)

1. **User Input & Rate Limit** *(Implemented)*: `AiController` + `AiRateLimitFilter` (`10` req/`60s` per user).
2. **Identity & Non-PII Context Builder** *(Implemented)*: Loads `CurrentUser.id()` facts only — no emails, phones, or tokens sent to LLMs.
3. **Prompt & Schema Builder** *(Implemented)*: Builds strict JSON `responseSchema` payloads (`GeminiLlmClient`).
4. **Bounded Tool Loop & Validation** *(Implemented — single-turn)*: `AgentService` (max `4` steps) + `AgentToolRegistry` (`5` tools, blocks `userId` arguments with `403`).
5. **Grounding & Corrective Retry** *(Implemented for structured endpoints)*: `AiStructuredExecutor` + `MonthlySummaryGrounder` + `JdAnalysisService` verify skills, projects, and numbers; retry once on invalid output.
6. **Proposal-Only Action Queue** *(Implemented)*: `AiProposalService` writes `PENDING` rows to `ai_proposals`; real tasks are created only on user approval.
7. **Deterministic Fallback & Cache** *(Implemented)*: `RuleRecommendationEngine`, `RuleJdAnalyzer`, and `AiCacheService`.
8. **Persistent Conversation Memory & RAG** *(Planned — not yet implemented)*: `ai_conversations` table (`PP-013`), expanded project/job/goal tools (`PP-012`).

---

## 5. Complete Request Flows (Step-by-Step)

### Primary Flow: Creating a Daily Task (`POST /api/tasks`)

```mermaid
sequenceDiagram
    actor User
    participant Modal as TaskFormModal.jsx
    participant Client as api/client.js
    participant Filters as Security Filters<br/>(JWT + DemoReadOnly)
    participant Ctrl as TaskController
    participant Svc as TaskService
    participant Repo as Task/DailyLog/History Repos
    participant DB as MySQL 8 (tasks, daily_logs, record_history)

    User->>Modal: Fills title, category, date, times & clicks "Create Task"
    Modal->>Modal: Validates title, date & endTime > startTime
    Modal->>Client: createTask(payload) -> POST /api/tasks (credentials: 'include')
    Client->>Filters: HTTP POST + HttpOnly pathpilot_token cookie
    Filters->>Filters: JwtAuthenticationFilter validates HS256 JWT -> SecurityContext<br/>DemoReadOnlyFilter verifies role != DEMO
    Filters->>Ctrl: TaskController.create(@Valid TaskRequest)
    Ctrl->>Svc: taskService.create(CurrentUser.id(), request)
    Svc->>Svc: Parses Category/Priority/Status, checks time range, computes reminder_at_utc
    Svc->>Repo: taskRepository.save(task) + ensureDayRecorded + recordHistory.save
    Repo->>DB: INSERT INTO tasks / daily_logs / record_history (UTC)
    DB-->>Svc: Saved entity with generated id
    Svc-->>Ctrl: TaskDto (201 Created)
    Ctrl-->>Client: JSON TaskDto
    Client-->>Modal: Resolves promise -> closes modal -> calls onSaved()
    Modal-->>User: DailyPlannerPage reloads task list & shows updated progress
```

**15-Step Walkthrough (Beginner View):**
1. **User clicks "Create Task"** inside the Daily Planner modal ([`TaskFormModal.jsx`](frontend/src/components/TaskFormModal.jsx)).
2. **Component captures state** (`title`, `category`, `taskDate`, `startTime`, `endTime`, `priority`, `status`, `notes`).
3. **Frontend validation** checks non-empty title, required date, and `endTime > startTime` before making a network call.
4. **API client** ([`frontend/src/api/client.js`](frontend/src/api/client.js)) calls `fetch('http://localhost:8080/api/tasks', { method: 'POST', credentials: 'include', ... })`.
5. **Spring Boot receives the request** on port `8080`.
6. **Security filters run**: `JwtAuthenticationFilter` parses the `HttpOnly` `pathpilot_token` cookie and populates `SecurityContext`; `DemoReadOnlyFilter` rejects `DEMO` accounts with `403`.
7. **`TaskController.create`** receives the request.
8. **DTO & `@Valid`** deserialize `TaskRequest` and run Jakarta Bean Validation (returning `400 VALIDATION_ERROR` via `GlobalExceptionHandler` if invalid).
9. **`TaskService.create`** receives `CurrentUser.id()` (never a client-sent user ID), computes duration and `reminder_at_utc` in the user's time zone, and runs inside `@Transactional`.
10. **Repositories save** to `tasks`, create/confirm `daily_logs` (`RECORDED`), and append an audit row to `record_history`.
11. **Hibernate / JPA** converts entity saves into parameterized SQL `INSERT` statements.
12. **MySQL 8** persists all three rows atomically within the transaction.
13. **Controller returns** `201 Created` with `TaskDto` JSON.
14. **Frontend `apiFetch`** parses JSON (or throws `ApiError` with `fieldErrors` if `4xx/5xx`).
15. **UI updates**: `TaskFormModal` closes and `DailyPlannerPage` refreshes tasks and progress rings.

### Other Implemented Flows (Verified in Code)
- **Registration & Login (`POST /api/auth/register`, `/login`)**: `AuthRateLimitFilter` limits per-IP attempts; `AuthService` hashes passwords with BCrypt (`register`), verifies credentials (`login`), creates an HS256 JWT (`30m` default or `7d` with `rememberMe`), and sets an `HttpOnly` cookie.
- **Dashboard Loading (`GET /api/progress/dashboard`)**: `DashboardService` gathers today's/monthly tasks, coding streak, 12-week GitHub heatmap, active project progress, recent job applications, and rule recommendation using `ProgressCalculator`.
- **Completing a Task (`PATCH /api/tasks/{id}/status`)**: Toggling a checkbox on Dashboard or Daily Planner updates status, writes `record_history`, and dispatches `notifyRemindersChanged()` so active browser reminder timers stay accurate.
- **Coding Practice Logging (`POST /api/coding`)**: `CodingService` saves `CodingActivity` (`MANUAL`) + `record_history`, refreshing the heatmap and honest streak.
- **GitHub Synchronization (`POST /api/github/sync`)**: `GitHubService` calls `GitHubClient` (using conditional `ETag` and optional AES-256-GCM decrypted PAT outside open DB transactions) and deduplicates events by `(user_id, external_event_id)`.
- **AI Assistance & Proposal Approval (`POST /api/ai/agent` -> `POST /api/ai/proposals/{id}/approve`)**: `AgentService` runs up to `4` bounded tools, saves suggestions as `PENDING` rows in `ai_proposals`, and only creates real `tasks` (`data_source = "AI"`) when the user clicks **Approve & Add Task** in `ApprovalInboxModal`.
- **Screenshot Upload (`POST /api/projects/{id}/media/upload`)**: `ProjectMediaStorageService` validates MIME type, `2 MB` size limit, and PNG/JPG/WebP magic bytes, writes a UUID filename outside the web root (`UPLOADS_DIR`), and serves it back only to the owner via `/api/projects/{id}/media/{mediaId}/file`.
- **Monthly Reports (`GET /api/reports/{yyyy-MM}`)**: `ReportService` computes a `SHA-256` `source_hash` over raw records; returns cached `snapshot_json` if unchanged, or recomputes and flags `updatedJustNow: true`.
- **Job Application Management (`POST /api/jobs`, `PATCH /api/jobs/{id}/status`, `POST /api/ai/jd-analysis`)**: Sanitizes pasted JDs, writes `job_status_history` and `job_followups`, and runs skill-gap analysis against Settings skills & projects.

---

## 6. Backend Directory Structure

```text
backend/
├── Dockerfile                              # Multi-stage Maven build + Temurin 17 JRE image
├── pom.xml                                 # Spring Boot 4.2.0, MySQL, Flyway, OpenAPI, JaCoCo
└── src/
    ├── main/
    │   ├── java/com/pathpilot/
    │   │   ├── PathPilotApplication.java   # Spring Boot entry point + @EnableScheduling
    │   │   ├── ai/                         # AgentService, AgentToolRegistry, GeminiLlmClient,
    │   │   │                               # AiStructuredExecutor, AiProposalService, Rule engines
    │   │   ├── auth/                       # AuthController, AuthService, Login/Register/User DTOs
    │   │   ├── coding/                     # CodingController, CodingService, heatmap & streak
    │   │   ├── common/                     # GlobalExceptionHandler, HealthController, SearchService,
    │   │   │                               # SlidingWindowRateLimiter, UrlValidationUtil
    │   │   ├── config/                     # SecurityConfig, AppProperties, OpenApiConfig
    │   │   ├── github/                     # GitHubController, GitHubService, GitHubClient, Scheduler
    │   │   ├── job/                        # JobController, JobService, Followups & StatusHistory
    │   │   ├── planner/                    # Task/DailyLog/Goal/Reminder controllers & services,
    │   │   │                               # PeriodBoundaryHelper, RecordHistory
    │   │   ├── progress/                   # DashboardController/Service, PeriodProgressService,
    │   │   │                               # ProgressCalculator, DemoDataSeeder
    │   │   ├── project/                    # ProjectController/Service, Milestones, Worklogs,
    │   │   │                               # ProjectMediaStorageService
    │   │   ├── report/                     # ReportController/Service, MonthEndReportScheduler
    │   │   ├── security/                   # JwtService, JwtAuthenticationFilter, CurrentUser,
    │   │   │                               # AuthRateLimitFilter, DemoReadOnlyFilter, AES-GCM
    │   │   └── user/                       # ProfileController/Service, User & UserProfile entities
    │   └── resources/
    │       ├── application.yml             # Base config (open-in-view: false, ddl-auto: validate)
    │       ├── application-local.yml       # Local MySQL defaults & local Swagger UI enabled
    │       ├── application-prod.yml        # Strict env vars, Hikari pool, SSL MySQL, SameSite=None
    │       └── db/migration/               # V1__init.sql .. V12__performance_indexes.sql
    └── test/java/com/pathpilot/            # 33 JUnit 5 / Mockito / MockMvc test classes
```

---

## 7. Frontend Directory Structure

```text
frontend/
├── Dockerfile                              # Node 22 build + Nginx 1.27 SPA static server
├── nginx.conf                              # try_files fallback & immutable /assets/ caching
├── vercel.json / public/_redirects         # SPA client-side route rewrites for Vercel / Netlify
├── package.json                            # React 18.3.1, Vite 7.3.8, Tailwind 3.4.17, Vitest 5.1.2
├── tailwind.config.js                      # Maps Tailwind colors/radii to CSS variables
├── vite.config.js                          # Port 5173 + Vitest jsdom setup
└── src/
    ├── main.jsx                            # Mounts React app + BrowserRouter
    ├── App.jsx                             # Lazy-loaded routes + ProtectedRoute/PublicOnlyRoute
    ├── api/client.js                       # Centralized fetch wrapper & 70+ API endpoint functions
    ├── config/app.js                       # Single APP_NAME ("PathPilot") & quote constants
    ├── context/AuthContext.jsx             # Authenticated user session state (/api/auth/me)
    ├── hooks/                              # useAiInbox.js, useReminders.js
    ├── layouts/AppShell.jsx                # Sidebar + TopBar + offline/demo banners + AI modals
    ├── pages/                              # LoginPage, WelcomePage, DashboardPage, Daily/Weekly/
    │                                       # MonthlyPlannerPage, CodingActivityPage, ProjectsPage,
    │                                       # MonthlyReportPage, SettingsPage
    ├── components/                         # CommandPalette, TopBar, Sidebar, TaskFormModal,
    │   ├── ai/                             # AgentAssistantModal, ApprovalInboxModal
    │   ├── coding/                         # ContributionHeatmap, DayActivityDrawer, PracticeFormModal
    │   ├── jobs/                           # JobApplicationsSection, JobDetailDrawer, JobFormModal
    │   ├── projects/                       # ProjectCard, ProjectDetailDrawer, ProjectFormModal
    │   └── reports/                        # LearningTargetsModal, ReportExtraSections
    ├── theme/tokens.css                    # Central CSS custom properties (colors, typography)
    ├── utils/                              # authValidation.js, taskCategories.js, urlValidation.js
    └── test/                               # 6 Vitest + React Testing Library test files (10 tests)
```

**How a Frontend Page Connects to a Backend Endpoint (Example):**
1. [`CodingActivityPage.jsx`](frontend/src/pages/CodingActivityPage.jsx) imports `fetchCodingHeatmap` and `createCodingActivity` from [`src/api/client.js`](frontend/src/api/client.js).
2. `client.js` calls `VITE_API_URL` (`http://localhost:8080`) at `/api/coding/heatmap` and `/api/coding` with `credentials: 'include'`.
3. [`CodingController.java`](backend/src/main/java/com/pathpilot/coding/CodingController.java) validates input, reads `CurrentUser.id()`, delegates to `CodingService`, and returns JSON.

---

## 8. Database Architecture & Flyway Migrations

### Overview & Verification Honesty
- **Engine & Configuration**: Designed for **MySQL 8.0** (`InnoDB`, `utf8mb4_unicode_ci`, UTC `DATETIME(6)` timestamps). Hibernate runs with `spring.jpa.hibernate.ddl-auto: validate` and `open-in-view: false`.
- **User Isolation**: Every table except `users` has a `user_id` foreign key referencing `users(id)` (`ON DELETE CASCADE`) and `(user_id, date)` or composite indexes (`V12`).
- **Verification Status**: All 12 migrations (`V1`–`V12`) and 21 `@Entity` classes are written and cross-checked in code, **but have NOT yet been executed against a live MySQL 8 instance on this machine** (local `mysqld.exe` lacks VC++ runtime DLLs and Docker is not installed).

### How Flyway Works in PathPilot
1. **What a migration is**: A numbered SQL file (`V1__init.sql`, `V2__add_user_phone.sql`, ...) that evolves the database structure step-by-step instead of relying on manual SQL edits.
2. **Why it is needed**: Ensures every developer laptop, Docker container, and cloud database builds the exact same 21 tables, constraints, and indexes.
3. **How it runs**: On Spring Boot startup (`spring.flyway.enabled: true`), Flyway checks `flyway_schema_history`, runs any pending `V*` scripts in order, and then Hibernate (`ddl-auto: validate`) verifies every Java `@Entity` matches the MySQL tables.

### Complete Database Table Reference (21 Tables across `V1`–`V12`)

| # | Table | Purpose | Important Relationships & Constraints |
| --- | --- | --- | --- |
| 1 | `users` | Login accounts & BCrypt hashes | `uk_users_email`, `uk_users_phone` (`V2`) |
| 2 | `user_profiles` | Name, timezone, target roles, skills, links, learning targets | `1:1` with `users` (`uk_user_profiles_user`) |
| 3 | `tasks` | Daily/weekly/monthly tasks, reminders, soft-delete | FK `user_id -> users(id)`, optional `goal_id -> goals(id)` |
| 4 | `goals` | Weekly/monthly goals & carry-forward links | FK `user_id -> users(id)` |
| 5 | `weekly_reviews` | Per-week reflection notes | `uk_weekly_reviews_user_week (user_id, week_start_date)` |
| 6 | `daily_logs` | Reflection notes & confirmed `REST_DAY` status | `uk_daily_logs_user_date (user_id, log_date)` |
| 7 | `learning_records` | Dated study topics & minutes spent | FK `user_id -> users(id)` |
| 8 | `coding_activities` | Manual coding practice logs (`MANUAL`) | FK `user_id -> users(id)`, soft-delete (`V7`) |
| 9 | `connected_accounts` | GitHub handle, ETag, AES-GCM encrypted token (`V7`) | `uk_connected_accounts_user_provider` |
| 10 | `github_events` | Imported GitHub commits/events (`IMPORTED`) | FK `connected_account_id`, `uk_github_events_user_ext` |
| 11 | `projects` | Portfolio projects, tech stack, links | FK `user_id -> users(id)`, soft-delete (`V8`) |
| 12 | `project_milestones` | Weighted milestones feeding project % | FK `project_id -> projects(id)` |
| 13 | `project_worklogs` | Dated project work entries & minutes | FK `project_id -> projects(id)` |
| 14 | `project_media` | Screenshot file metadata & video links (`V8`) | FK `project_id -> projects(id)` |
| 15 | `job_applications` | Tracked jobs, sanitized JDs, checklists, AI JD JSON | FK `user_id -> users(id)`, soft-delete (`V9`, `V10`) |
| 16 | `job_status_history` | Audit timeline of job status changes | FK `job_application_id -> job_applications(id)` |
| 17 | `job_followups` | Follow-up due dates & UTC reminder timestamps (`V9`) | FK `job_application_id -> job_applications(id)` |
| 18 | `monthly_reports` | Cached `yyyy-MM` snapshots, `source_hash`, AI summary (`V10`, `V11`) | `uk_monthly_reports_user_month (user_id, report_month)` |
| 19 | `ai_proposals` | `PENDING`/`APPROVED`/`REJECTED` AI task drafts | FK `user_id -> users(id)`, `proposed_payload` JSON |
| 20 | `notification_preferences` | Browser opt-in, lead minutes, quiet hours (`V6`) | `1:1` with `users` |
| 21 | `record_history` | Immutable audit log across tasks, coding, projects, proposals | FK `user_id -> users(id)` |

```mermaid
erDiagram
    users ||--|| user_profiles : "has"
    users ||--|| notification_preferences : "configures"
    users ||--o{ tasks : "owns"
    users ||--o{ goals : "sets"
    goals ||--o{ tasks : "optional link"
    users ||--o{ daily_logs : "records"
    users ||--o{ learning_records : "logs"
    users ||--o{ coding_activities : "logs"
    users ||--o{ connected_accounts : "connects"
    connected_accounts ||--o{ github_events : "syncs"
    users ||--o{ projects : "builds"
    projects ||--o{ project_milestones : "has"
    projects ||--o{ project_worklogs : "has"
    projects ||--o{ project_media : "attaches"
    users ||--o{ job_applications : "tracks"
    job_applications ||--o{ job_status_history : "audits"
    job_applications ||--o{ job_followups : "schedules"
    users ||--o{ monthly_reports : "caches"
    users ||--o{ ai_proposals : "reviews"
    users ||--o{ record_history : "audits"
```

### Migration Sequence (`backend/src/main/resources/db/migration/`)
- `V1__init.sql` — Initial 18 core tables, UTC timestamps, foreign keys, `(user_id, date)` indexes.
- `V2__add_user_phone.sql` — Adds unique `phone` column on `users`.
- `V3__dashboard_fields.sql` — Adds task priority/duration and initial profile link columns.
- `V4__planner_daily_fields.sql` — Adds task times, carry-forward/reschedule links, reminders, soft-delete.
- `V5__weekly_monthly_planner.sql` — Adds goal counts/categories/soft-delete and `weekly_reviews` table.
- `V6__reminders_and_notifications.sql` — Adds `tasks.reminder_at_utc` and browser notification preferences.
- `V7__coding_and_github_fields.sql` — Adds coding topics/difficulty/result, encrypted GitHub PAT & ETag fields.
- `V8__projects_and_profile_settings.sql` — Adds `project_media` table, soft-delete, `skills_json`, `target_roles_json`.
- `V9__job_applications_and_followups.sql` — Adds `job_followups` table, JD, interview checklist, soft-delete.
- `V10__ai_jd_analysis_and_monthly_summary.sql` — Persists AI JD analysis & AI monthly summary JSON.
- `V11__monthly_report_snapshots.sql` — Adds `snapshot_json`, `source_hash`, `snapshot_closed`, `learning_targets_json`.
- `V12__performance_indexes.sql` — Adds composite indexes for N+1 prevention, Approval Inbox, and history lookups.

See [`docs/erd.md`](docs/erd.md) for full column-level diagrams.

---

## 9. API Architecture & Endpoint Reference

All APIs use JSON (except screenshot upload `multipart/form-data` and file download binary stream) and return consistent `ApiErrorResponse` payloads (`timestamp`, `status`, `code`, `message`, `fieldErrors`) via `GlobalExceptionHandler`. Detailed request/response payloads are in [`docs/api.md`](docs/api.md).

| Module | Method & Endpoint(s) | Purpose | Auth | Status |
| --- | --- | --- | --- | --- |
| **Health** | `GET /api/health` | Liveness check + `demoEnabled` flag | Public | MockMvc verified |
| **Auth** | `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/auth/logout`, `GET /api/auth/me` | Account creation, BCrypt login, `HttpOnly` JWT cookie | Public (`register`/`login`/`logout`), Cookie (`me`) | MockMvc verified |
| **Profile** | `GET /api/profile`, `PUT /api/profile`, `GET /api/profile/links`, `PUT /api/profile/links` | Timezone, target roles, skill levels, `https://` profile links | Cookie (`USER`/`DEMO` read) | MockMvc verified |
| **Progress** | `GET /api/progress/dashboard`, `GET /api/progress/weekly`, `GET /api/progress/monthly` | Dashboard, weekly & monthly metrics (`ProgressCalculator`) | Cookie | MockMvc verified |
| **Tasks** | `GET /api/tasks`, `/unfinished-before`, `/month-summary`, `POST /api/tasks`, `PUT /api/tasks/{id}`, `PATCH /api/tasks/{id}/status`, `/reminder`, `DELETE /api/tasks/{id}`, `POST /api/tasks/carry-forward`, `GET /api/tasks/{id}/history` | Task CRUD, rescheduling, carry-forward, reminders, audit history | Cookie | MockMvc verified |
| **Daily Logs** | `GET /api/daily-logs/{date}`, `PUT /api/daily-logs/{date}`, `POST /api/daily-logs/{date}/rest-day`, `GET/POST /api/learning-records` | Daily reflection notes, rest days, learning minutes | Cookie | MockMvc verified |
| **Goals & Reviews** | `GET/POST /api/goals`, `PUT/DELETE /api/goals/{id}`, `POST /api/goals/carry-forward`, `GET/POST /api/planner/weekly-review` | Weekly/monthly goals & weekly reflections | Cookie | MockMvc verified |
| **Reminders** | `GET/PUT /api/notifications/preferences`, `GET /api/reminders/upcoming` | Lead time, quiet hours, upcoming task & follow-up reminders | Cookie | MockMvc verified |
| **Coding** | `GET/POST /api/coding`, `PUT/DELETE /api/coding/{id}`, `GET /api/coding/{id}/history`, `/heatmap`, `/day/{date}`, `/streak` | Practice CRUD, source-separated heatmap, honest streak | Cookie | MockMvc verified |
| **GitHub** | `POST /api/github/connect`, `GET /api/github/status`, `POST /api/github/sync`, `GET /api/github/repos`, `GET /api/github/events` | Verify handle, optional encrypted PAT, ETag sync | Cookie (Live API unverified) | Mocked client verified |
| **Projects** | `GET/POST /api/projects`, `GET/PUT/PATCH/DELETE /api/projects/{id}`, `/milestones/*`, `/worklogs/*`, `/media/upload`, `/media/video`, `/media/{mediaId}/file`, `DELETE /media/{mediaId}` | Portfolio projects, milestones, work logs, screenshot uploads | Cookie | MockMvc verified |
| **Jobs** | `GET/POST /api/jobs`, `GET /api/jobs/stats`, `GET /api/jobs/{id}`, `PUT/PATCH/DELETE`, `/checklist`, `/followups/upcoming`, `/followups/{id}/done`, `/reschedule` | Job pipeline, status history, prep checklist, follow-ups | Cookie | MockMvc verified |
| **Reports** | `GET /api/reports/{yyyy-MM}`, `POST /api/reports/{yyyy-MM}/regenerate`, `GET /api/reports/{yyyy-MM}/export`, `PUT /api/reports/learning-targets` | Cached reproducible monthly snapshots & JSON export | Cookie | MockMvc verified |
| **AI & Inbox** | `GET /api/ai/recommendation`, `POST /api/ai/jd-analysis`, `GET /api/ai/jd-analysis/{jobId}`, `POST /api/ai/monthly-summary/{yyyy-MM}`, `GET /api/ai/proposals`, `POST /api/ai/proposals/task`, `/tasks/batch`, `/{id}/approve`, `/{id}/reject`, `POST /api/ai/agent` | Recommendations, JD gap analysis, monthly AI summary, bounded agent, Approval Inbox | Cookie + Rate Limited (Live Gemini unverified) | Mocked LLM verified |
| **Search** | `GET /api/search?q=...` | User-scoped global search across tasks, projects, jobs, coding | Cookie | MockMvc verified |

---

## 10. Authentication & Security Architecture

- **Password Storage**: Hashed exclusively with `BCryptPasswordEncoder` (`AuthService`).
- **Stateless `HttpOnly` JWT Cookie**: HS256 JWT (`JwtService`) stored in an `HttpOnly` cookie (`pathpilot_token`, `30`-minute default or `7`-day when `rememberMe: true`). Never stored in `localStorage`.
- **Strict Tenant / User Isolation**: Every protected controller reads `CurrentUser.id()` from `SecurityContextHolder`; every repository query filters by `userId`. Verified across all domains in `TwoUserIsolationTest`.
- **CORS & Security Headers**: `SecurityConfig` restricts CORS origins to `CORS_ALLOWED_ORIGINS` (`allowCredentials: true`) and enforces `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, and `Referrer-Policy: strict-origin-when-cross-origin`.
- **Rate Limiting**: `SlidingWindowRateLimiter` protects `/api/auth/login`, `/api/auth/register` (per IP, default `5`/min in `application.yml`, `10`/min in `.env.example`), and `/api/ai/**` + report regenerate (per `userId`, `10`/min) with stale-bucket pruning.
- **Secret & Token Encryption**: `TokenEncryptionService` encrypts optional GitHub PATs with AES-256-GCM before saving to `connected_accounts` and never returns tokens to React. `LLM_API_KEY` stays strictly server-side.
- **Upload & URL Hardening**: `ProjectMediaStorageService` enforces `2 MB` max size, MIME allow-list, PNG/JPG/WebP magic-byte verification, UUID filenames outside web static folders, and owner-only download. `UrlValidationUtil` enforces `http://` or `https://` (`https://` only for Settings profile links).
- **Demo Account Protection**: `DemoReadOnlyFilter` rejects non-GET/HEAD/OPTIONS requests for `ROLE_DEMO` with `403 DEMO_READ_ONLY` (except login/register/logout), and `AuthService` masks the demo phone to `0000000000`.
- **Pending Security Hardening (`PP-005`)**: CSRF is currently disabled (`csrf().disable()`). When cross-domain cookies use `JWT_COOKIE_SAME_SITE=None` in production, adding Origin/Referer or custom-header (`X-Requested-With`) verification on mutating requests is scheduled before production deployment.

---

## 11. AI Agent Architecture

PathPilot's AI layer is **not** an unconstrained chatbot. See [`docs/ai.md`](docs/ai.md) for schema and prompt rules.

```mermaid
flowchart LR
    User["User Question / Feature Trigger"] --> Guard["AiRateLimitFilter (10 req/60s) + CurrentUser.id()"]
    Guard --> KeyCheck{"LLM_API_KEY Configured?"}
    KeyCheck -- "No" --> Fallback["Deterministic Java Fallbacks (RULE)<br/>RuleRecommendationEngine / RuleJdAnalyzer / Local Tools"]
    KeyCheck -- "Yes" --> Loop["Bounded Agent Loop (MAX_TOOL_CALLS = 4)<br/>or AiStructuredExecutor (1 corrective retry)"]
    Loop --> ToolCheck["AgentToolRegistry.validateToolInput()<br/>(Blocks userId/uid args -> 403)"]
    ToolCheck --> Tools["5 Allowed Tools:<br/>getRecordedActivity, calculateProgress,<br/>findOverdueTasks, analyzeJobDescription, proposeTask"]
    Tools -->|"proposeTask"| Inbox[("ai_proposals (PENDING)")]
    Inbox -->|"User clicks Approve"| RealTask[("tasks + daily_logs + record_history")]
    Loop --> Reply["Grounded Response + SourceTag (AI/RULE) + Tool Trace"]
    Fallback --> Reply
```

### Key Guardrails
- **5 Bounded Tools (`AgentToolRegistry`)**: `getRecordedActivity`, `calculateProgress`, `findOverdueTasks`, `analyzeJobDescription`, and `proposeTask`. The LLM can **never** pass `userId` (`403 FORBIDDEN_TOOL_ARGUMENT`), delete records, or insert real tasks directly.
- **Numeric & Skill Grounding**: `MonthlySummaryGrounder` rejects any LLM summary citing numbers absent from the saved monthly snapshot; `JdAnalysisService` rejects hallucinated `matchedSkills`, `weakAreas` not marked `Beginner`, or non-owned projects.
- **Caching & Fallbacks**: `AiCacheService` caches daily recommendations (`6h`) and monthly summaries (`12h`) per user; missing keys, timeouts, or quota limits (`429`) degrade gracefully to deterministic Java rule outputs (`SourceTag: RULE`).

### Planned AI Agent Evolution (`PP-012`, `PP-013`, Future)
- Corrective JSON parse retry inside `AgentService` + intent-aware offline fallback.
- Additional read tools (`listActiveProjects`, `listJobApplications`, `listGoalsAndSkills`).
- Persistent multi-turn conversation tables (`ai_conversations`, `ai_messages`) and career/learning/job intelligence workflows.

---

## 12. External Integrations

| Integration | Type | Technology / Endpoint | Auth & Security | Current Status |
| --- | --- | --- | --- | --- |
| **Google Gemini** | Real REST API (Optional) | `GeminiLlmClient` -> `LLM_BASE_URL/models/{model}:generateContent` | `x-goog-api-key` header from server `LLM_API_KEY`; never exposed to browser | Mocked `LlmClient` tested; **live API unverified** |
| **GitHub** | Real REST API v2022-11-28 | `GitHubClient` -> `/users/{u}`, `/events`, `/repos` with `ETag` | Public (60/hr) or optional AES-256-GCM encrypted PAT (5,000/hr) | Mocked `HttpClient` tested; **live API unverified** |
| **LeetCode / CodingBat / LinkedIn / Portfolio** | Outbound Bookmark Links Only | Saved `https://` URLs in `user_profiles` (`ProfileQuickLinkPills`) | Validated by `UrlValidationUtil`; **never scraped or faked** | Implemented |
| **Browser Notifications** | Browser Web API | `window.Notification` + `useReminders` timers | Opt-in in `/app/settings`; **open-tab only** (no Web Push Service Worker yet) | Code implemented; live browser untested |

---

## 13. Complete Feature Guide

| Module & Route(s) | What It Does & How to Use | Frontend & Backend Components | Database & AI Dependencies | Status & Limitations |
| --- | --- | --- | --- | --- |
| **Auth & Intro** (`/login`, `/welcome`) | Sign up, sign in with email/phone + `Remember me`, or inspect read-only demo | `LoginPage.jsx`, `WelcomePage.jsx`, `AuthController/Service`, `DemoReadOnlyFilter` | `users`, `user_profiles` | MockMvc + RTL verified; live MySQL untested |
| **Dashboard** (`/app/dashboard`) | View timezone greeting, daily ring, interactive Today's Focus checkboxes, streak, GitHub mini-heatmap, active project, jobs, follow-ups, AI suggestion | `DashboardPage.jsx`, `DashboardController/Service`, `ProgressCalculator` | Reads across tasks, coding, GitHub, projects, jobs | MockMvc verified; live DB/browser untested |
| **Daily / Weekly / Monthly Planners** (`/app/planner/*`) | Plan tasks with priorities/times/reminders, carry unfinished tasks forward, log learning topics, confirm rest days, manage goals & weekly reviews | `Daily/Weekly/MonthlyPlannerPage.jsx`, `TaskController`, `DailyLogController`, `GoalController` | `tasks`, `daily_logs`, `learning_records`, `goals`, `weekly_reviews`, `record_history` | MockMvc verified; live DB untested |
| **Coding & GitHub** (`/app/coding`) | Log manual DSA/coding practice, filter/paginate, inspect combined vs manual vs GitHub heatmap & day drawer, sync GitHub repos/events | `CodingActivityPage.jsx`, `CodingController/Service`, `GitHubController/Service` | `coding_activities`, `connected_accounts`, `github_events` | Mocked tests pass; live GitHub & DB untested |
| **Projects & Jobs** (`/app/projects`, `/app/projects/:id`) | Manage projects, weighted milestones, work logs, screenshots/videos; track job pipeline, interview checklist, follow-ups, and AI JD gap analysis | `ProjectsPage.jsx`, `JobApplicationsSection.jsx`, `ProjectController`, `JobController` | `projects`, `project_*`, `job_*`; optional `JdAnalysisService` | MockMvc verified; prod disk uploads ephemeral |
| **Monthly Reports** (`/app/reports/:yyyy-MM`) | Inspect reproducible cached monthly metrics, set per-tech hour targets, regenerate AI summary, export JSON, or print A4 PDF | `MonthlyReportPage.jsx`, `ReportController/Service`, `MonthEndReportScheduler` | `monthly_reports`, `user_profiles.learning_targets_json` | MockMvc verified; live DB & print untested |
| **AI Assistant & Inbox** (Top Bar **Ask AI** / **Inbox**) | Ask questions grounded in your records; approve/reject drafted tasks before they touch your planner | `AgentAssistantModal.jsx`, `ApprovalInboxModal.jsx`, `AiController`, `AgentService` | `ai_proposals`; optional Gemini API | Mocked tests pass; stateless single-turn; live Gemini untested |
| **Global Search & Reminders** (`Ctrl+K` / Bell / `/app/settings`) | Search workspace records (`Ctrl+K`), configure timezone, target roles, skills, profile links, lead times & quiet hours | `CommandPalette.jsx`, `SettingsPage.jsx`, `SearchController`, `ReminderController` | `user_profiles`, `notification_preferences` | CommandPalette RTL + isolation verified; open-tab reminders only |

---

## 14. Windows Installation & Local Development

### Step 1 — Prerequisites
Verify tools in **PowerShell**:
```powershell
git --version
java -version
mvn -version
node -v
npm.cmd -v
```
Required versions: **Java JDK 17+** (17, 21, or 24), **Apache Maven 3.9+**, **Node.js 20/22 LTS**, **MySQL 8.0** (or **Docker Desktop**), and **Git**.

> **Windows Notes:**
> - If PowerShell blocks `npm` (`npm.ps1 cannot be loaded because running scripts is disabled`), use **`npm.cmd`** (`npm.cmd install`, `npm.cmd run dev`, `npm.cmd test`, `npm.cmd run build`) or Command Prompt (`cmd`).
> - If tools are installed on another drive (for example `D:\Program Files\Java\jdk-24`, `D:\Program Files\apache-maven-3.9.11`, `D:\Program Files\nodejs`), add their `bin` folders and `JAVA_HOME` to Windows **Environment Variables**, or set them per PowerShell session:
>   ```powershell
>   $env:JAVA_HOME = 'D:\Program Files\Java\jdk-24'
>   $env:PATH = "D:\Program Files\Java\jdk-24\bin;D:\Program Files\apache-maven-3.9.11\bin;D:\Program Files\nodejs;$env:PATH"
>   ```

### Step 2 — Clone & Enter Project Directory
```powershell
cd $HOME\Documents
git clone https://github.com/dhanush-babu-M/AI-Driven-Full-Stack-Application.git
cd AI-Driven-Full-Stack-Application\pathpilot
```

### Step 3 — Configure Environment Variables
Backend and frontend use **separate** env files:
1. **Backend (`pathpilot\.env`)**:
   ```powershell
   Copy-Item .env.example .env
   ```
   Edit `.env`: set `DB_USERNAME`, `DB_PASSWORD`, and a random 32+ character `JWT_SECRET`.
2. **Frontend (`pathpilot\frontend\.env.local`)**:
   ```powershell
   Copy-Item frontend\.env.example frontend\.env.local
   ```
   This sets `VITE_API_URL=http://localhost:8080`.

<details>
<summary>Complete Environment Variable Reference (`.env.example` & `frontend/.env.example`)</summary>

| Variable | Side | Default (`local` / `prod`) | Purpose |
| --- | --- | --- | --- |
| `SPRING_PROFILES_ACTIVE` | Backend | `local,demo` in `.env.example` (`local` default) | Active Spring profiles (`local`, `demo`, `prod`) |
| `PORT` | Backend | `8080` | Spring Boot HTTP port |
| `DB_URL` | Backend | Empty locally (built from `DB_HOST/PORT/NAME`) | Full JDBC URL (TLS MySQL in prod) |
| `DB_HOST` / `DB_PORT` / `DB_NAME` | Backend | `127.0.0.1` (`localhost` in local yml) / `3306` / `pathpilot` | MySQL host, port, schema |
| `DB_USERNAME` / `DB_PASSWORD` | Backend | `root` / empty (`local` yml); required in `prod` | MySQL credentials |
| `MYSQL_ROOT_PASSWORD` | Docker | Set in `.env` | MySQL root password for `docker-compose.yml` |
| `CORS_ALLOWED_ORIGINS` | Backend | `http://localhost:5173` (required in `prod`) | Allowed browser origins |
| `JWT_SECRET` | Backend | Local dev fallback (`prod` requires `>= 32` bytes) | HS256 JWT signing secret |
| `JWT_EXPIRATION_MINUTES` | Backend | `30` (`Remember me` uses `7` days) | Standard session & cookie lifetime |
| `JWT_COOKIE_NAME` / `SECURE` / `SAME_SITE` | Backend | `pathpilot_token` / `false` (`local`), `true` (`prod`) / `Lax` (`local`), `None` (`prod`) | `HttpOnly` cookie flags |
| `AUTH_RATE_LIMIT_MAX` / `WINDOW_SECONDS` | Backend | `5` (`application.yml`) or `10` (`.env.example`) / `60` | Per-IP login & register limit |
| `AI_RATE_LIMIT_MAX` / `WINDOW_SECONDS` | Backend | `10` / `60` | Per-user AI endpoint limit |
| `GITHUB_TOKEN_ENCRYPTION_KEY` | Backend | Local fallback in `application-local.yml` | Encrypts optional user GitHub PATs (AES-GCM) |
| `LLM_PROVIDER` / `LLM_API_KEY` | Backend | `gemini` / *(empty)* | Optional Google Gemini key (blank uses `RULE` fallbacks) |
| `LLM_MODEL` / `LLM_BASE_URL` | Backend | `gemini-3.5-flash-lite` / `https://generativelanguage.googleapis.com/v1beta` | Gemini model & endpoint |
| `LLM_TIMEOUT_MS` / `LLM_MAX_RETRIES` | Backend | `15000` / `2` | LLM timeout & retry budget |
| `UPLOADS_DIR` | Backend | `./uploads` (`/app/uploads` in Docker) | Project screenshot storage directory |
| `SWAGGER_ENABLED` | Backend | `true` (`local`) / `false` (`prod`) | Controls `/swagger-ui.html` |
| `VITE_API_URL` | Frontend | `http://localhost:8080` | Base URL for React `fetch` calls |

</details>

### Step 4 — Configure MySQL 8
Open **MySQL 8.0 Command Line Client** (ensure `MySQL80` Windows service is **Running**, or install VC++ x64 Redistributable if `mysqld.exe` fails to start) and run:
```sql
CREATE DATABASE IF NOT EXISTS pathpilot CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'pathpilot'@'localhost' IDENTIFIED BY 'change_me_local_password';
GRANT ALL PRIVILEGES ON pathpilot.* TO 'pathpilot'@'localhost';
FLUSH PRIVILEGES;
```
Do **not** create tables manually — Flyway runs `V1`–`V12` automatically when the backend starts.

---

## 15. Running the Application (3-Terminal Guide)

- **Terminal 1 — Database**: Ensure Windows service `MySQL80` is running on port `3306` (or start Docker MySQL via `docker compose up -d mysql`).
- **Terminal 2 — Backend (`http://localhost:8080`)**:
  ```powershell
  cd "pathpilot"
  Get-Content .env | ForEach-Object {
    if ($_ -match '^\s*([^#][^=]*)\s*=\s*(.*)\s*$') {
      [Environment]::SetEnvironmentVariable($matches[1].Trim(), $matches[2].Trim(), 'Process')
    }
  }
  cd backend
  mvn spring-boot:run "-Dspring-boot.run.profiles=local,demo"
  ```
  Verify: `http://localhost:8080/api/health` returns `{"status":"UP","appName":"PathPilot",...,"demoEnabled":true}`. Swagger UI (local profile): `http://localhost:8080/swagger-ui.html`.
- **Terminal 3 — Frontend (`http://localhost:5173`)**:
  ```powershell
  cd "pathpilot\frontend"
  npm.cmd install
  npm.cmd run dev
  ```
  Open `http://localhost:5173` -> register an account or use **Try Read-Only Demo Account** (`demo@pathpilot.local` / `DemoUser123`, read-only protected by `DemoReadOnlyFilter`).
- **Stopping**: Press `Ctrl + C` in Terminal 2 and Terminal 3.

### Common Troubleshooting
| Symptom | Cause | Fix |
| --- | --- | --- |
| `npm.ps1 cannot be loaded` | PowerShell execution policy | Run `npm.cmd` instead of `npm`, or use Command Prompt |
| `mysqld.exe` exits `-1073741515` | Missing Visual C++ x64 runtime | Install latest VC++ Redistributable (x64) and reconfigure MySQL 8 |
| `Communications link failure` (port `3306`) | MySQL not running | Start `MySQL80` service or `docker compose up -d mysql` |
| `Access denied` on backend startup | `.env` not loaded into PowerShell | Run the PowerShell `.env` loader snippet in Terminal 2 first |
| `Failed to delete ...\target\` on `mvn clean` | OneDrive sync file lock | Run `mvn test` or `mvn package` directly without `clean` |

---

## 16. Testing Guide

| Layer | Command (Windows) | Verified Result (`2026-11-30`) | Scope & Honesty Note |
| --- | --- | --- | --- |
| **Backend Unit & MockMvc** | `cd backend && mvn -B test` | **101 / 101 passed**, 0 failed, 0 skipped across 33 suites (`79.2%` line / `52.1%` branch JaCoCo) | Includes `TwoUserIsolationTest`, `RateLimitFilterTest`, `DemoReadOnlyFilterTest`, `AiIntegrationTest` (all integration tests exclude DataSource/Flyway and stub repos with Mockito; `LlmClient` & `GitHubClient` mocked) |
| **Backend Package** | `cd backend && mvn -B -DskipTests package` | Verified (`2026-11-29` JAR built) | Produces runnable Spring Boot fat JAR |
| **Frontend Component Tests** | `cd frontend && npm.cmd test` | **10 / 10 passed** across 6 files | Covers `LoginPage`, `AgentAssistantModal`/`ApprovalInboxModal`, `PracticeFormModal`, `ActivitySummarySection`/`ProgressRing`, `CommandPalette`, `Sidebar` |
| **Frontend Prod Build** | `cd frontend && npm.cmd run build` | **Passed** (`817` modules into `frontend/dist/`) | Verified after Milestone 1 test updates |
| **Live MySQL / E2E / Live AI** | — | **Not yet executed** | Blocked locally until MySQL/Docker is running and `LLM_API_KEY` is supplied |

---

## 17. Docker & Container Infrastructure

*(Configured and ready in repo; **not yet verified at runtime on this machine** because Docker Desktop is not installed locally.)*

- **[`docker-compose.yml`](docker-compose.yml)**: Runs `mysql:8.0` (port `3306`, persistent `pathpilot_mysql_data` volume, healthcheck) and `backend` built from [`backend/Dockerfile`](backend/Dockerfile) (multi-stage `maven:3.9.9-eclipse-temurin-17-alpine` -> `eclipse-temurin:17-jre-alpine`, `70%` RAM cap for 512 MB containers, `/app/uploads` volume, port `8080`).
- **[`frontend/Dockerfile`](frontend/Dockerfile)**: Builds static assets with `node:22-alpine` (`ARG VITE_API_URL`) and serves via `nginx:1.27-alpine` using [`frontend/nginx.conf`](frontend/nginx.conf) (`try_files $uri $uri/ /index.html`).
- Commands when Docker Desktop is running:
  ```powershell
  Copy-Item .env.example .env
  docker compose up --build -d
  docker compose down          # keeps pathpilot_mysql_data volume
  ```

---

## 18. Deployment Architecture

Prepared blueprints (**not yet deployed to live cloud URLs**):

| Tier | Planned Service | Config File | Production Notes |
| --- | --- | --- | --- |
| **Database** | TiDB Cloud Starter (or managed MySQL 8 TLS) | [`application-prod.yml`](backend/src/main/resources/application-prod.yml) | Set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`; Flyway validates on boot |
| **Backend** | Render Docker Web Service | [`render.yaml`](render.yaml), [`backend/Dockerfile`](backend/Dockerfile) | Health check `/api/health`; set `JWT_SECRET` (`>=32` bytes), `CORS_ALLOWED_ORIGINS`, `JWT_COOKIE_SECURE=true`, `JWT_COOKIE_SAME_SITE=None`, optional `LLM_API_KEY` & `GITHUB_TOKEN_ENCRYPTION_KEY` |
| **Frontend** | Vercel (or Netlify) | [`frontend/vercel.json`](frontend/vercel.json), [`frontend/public/_redirects`](frontend/public/_redirects) | Root directory `frontend`, build `npm run build`, output `dist`, env `VITE_API_URL=https://<backend-domain>` |
| **CI/CD** | GitHub Actions | [`.github/workflows/ci.yml`](.github/workflows/ci.yml) | Runs `mvn -B test`, `mvn -B -DskipTests package`, `npm ci`, `npm test`, `npm run build` on `main` |
| **Media Caveat** | Ephemeral `/app/uploads` on Render | [`ProjectMediaStorageService.java`](backend/src/main/java/com/pathpilot/project/ProjectMediaStorageService.java) | Local disk resets on container restart; S3/R2 adapter planned (`PP-015`) |

---

## 19. Current Status, Completion Scorecard & Roadmap

Detailed evidence and task IDs live in [`docs/audit.md`](docs/audit.md), [`docs/roadmap.md`](docs/roadmap.md), and [`PROGRESS.md`](PROGRESS.md).

- **Implementation Completeness**: **89.8%**
- **Verification / Testing Completeness**: **49.5%**
- **Deployment Readiness**: **40.0%**
- **Overall Weighted Completeness**: **65.1%** *(Target before cloud deploy: **85%+**)*

### Prioritized Horizons
- **NOW**: `PP-005` CSRF Origin/custom-header hardening for `SameSite=None`; `PP-007` local MySQL 8 / Docker boot & Flyway `V1`–`V12` verification *(user OS action needed)*.
- **NEXT**: `PP-008` real-MySQL integration tests; `PP-009` ESLint + expanded page tests; `PP-010` 12-workflow browser E2E smoke test; `PP-011` CI lint & MySQL service check.
- **LATER**: `PP-012` & `PP-013` bounded agent upgrades (JSON parse retry, project/job/goal tools, persistent `ai_conversations`); `PP-014` live Gemini & GitHub verification; `PP-015` S3/R2 storage; `PP-016` TiDB + Render + Vercel deployment.
- **FUTURE VISION**: `PP-017` Career, Learning, Coding, Project & Job Intelligence + Web Push Service Worker + Redis rate limiting.

---

## 20. Future PathPilot Vision

Once the MySQL runtime, security hardening, and E2E foundation are verified, PathPilot will evolve progressively into a complete personal AI career companion:
- **Career & Learning Intelligence**: Multi-week study roadmaps, skill-gap tracking, and spaced-repetition revision plans driven by real progress rates.
- **Coding & Project Intelligence**: Weak-topic DSA recommendations and automated milestone/portfolio feedback.
- **Job & Interview Intelligence**: Tailored interview drills grounded in saved projects and job descriptions.
- **Persistent Contextual AI**: Multi-turn memory (`ai_conversations`), optional retrieval over the user's own work logs/notes, and background Web Push reminders.

---

## 21. License

This project is licensed under the **MIT License** — see [`LICENSE`](LICENSE) for details.
