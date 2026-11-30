# PathPilot — Honest Engineering Audit & Completion Scorecard

> **Audit Date:** 2026-11-30  
> **Scope:** Full codebase inspection, toolchain discovery, test execution, and runtime/DB readiness check on the local Windows workspace (`pathpilot/`).  
> **Rule:** Existence of source files or mocked tests never counts as `COMPLETE AND VERIFIED`.

---

> **Note:** After completing Milestone 1 fixes (`PP-002`, `PP-003`, `PP-004` rate-limit pruning, `PP-006`, and `PP-009` auth/AI tests), backend tests stand at **`101/101`** (`79.2%` line coverage) and frontend tests at **`10/10`** across `6` suites.

---

## 1. Executive Summary & Separation of Percentages

| Metric | Current Score | Target (Pre-Production) | Basis |
| --- | ---: | ---: | --- |
| **Implementation Completeness** | **89.0%** | 95%+ | Core backend (15 controllers, 134 classes), React 18 frontend (all routes), Flyway `V1`–`V12`, AI rule/Gemini clients, and deployment blueprints are written. Gaps: AI multi-turn persistence/tools, CSRF origin/header hardening, frontend ESLint, persistent media storage. |
| **Verification / Testing Completeness** | **46.5%** | 85%+ | Backend `98/98` unit + mocked MockMvc tests pass (`79.1%` line / `52.1%` branch JaCoCo); frontend `6/6` Vitest/RTL tests and Vite build pass. **0% verified against live MySQL 8**, **0% live browser E2E**, **0% live Gemini/GitHub API**. |
| **Deployment Readiness** | **40.0%** | 90%+ | `Dockerfile`s, `docker-compose.yml`, `render.yaml`, `vercel.json`, `application-prod.yml`, and `.github/workflows/ci.yml` exist, but local MySQL/Docker cannot run on this Windows OS yet, DB migrations are unverified, and cloud services are not provisioned. |
| **Overall Weighted Completeness** | **62.2%** | **85%+** | Weighted deliverable score across all 9 engineering categories below. |

---

## 2. Weighted Category Scorecard

Formula per category:  
`Earned = Weight × (0.55 × Implementation_Ratio + 0.45 × Verification_Ratio)` (rounded to 0.1; Testing & Documentation scored directly on deliverable completeness and verification).

| # | Category | Weight | Impl. | Verif. | Earned | Remaining | Primary Blockers / Gaps |
| --- | --- | ---: | ---: | ---: | ---: | ---: | --- |
| 1 | Backend (Java / Spring Boot) | 15% | 95% | 70% | **12.6** *(adjusted -1.0 for transaction/bug defects -> **11.6**)* | 3.4 | `@Transactional` spans Gemini/GitHub HTTP calls; `GitHubService.connect` `"RATE_LIMITED"` typo; `SearchService` null-topic formatting; `ProjectController.toggleMilestoneComplete` missing `@Valid`; `UserDetailsServiceAutoConfiguration` warning. |
| 2 | Frontend (React / Vite / Tailwind) | 15% | 92% | 50% | **10.2** | 4.8 | Only 6 Vitest tests across 4 files; no ESLint script; no automated tests for Auth, Dashboard, Planners, Reports, Settings, or AI modals; no live browser E2E run yet. |
| 3 | Frontend / Backend Integration | 10% | 95% | 20% | **5.5** | 4.5 | API client & routes align statically, `credentials: 'include'` configured, but **not yet verified end-to-end** against running Spring Boot + MySQL. |
| 4 | Database & Persistence (MySQL / Flyway) | 10% | 95% | 0% | **4.0** | 6.0 | `V1`–`V12` (21 tables) written, **0% verified against MySQL 8**. All backend integration tests exclude `DataSourceAutoConfiguration` & `FlywayAutoConfiguration`. Local MySQL binary fails with `-1073741515` (missing VC++ runtime) and Docker is not installed. |
| 5 | AI Agent & Intelligence | 15% | 78% | 55% | **9.6** | 5.4 | Swappable `LlmClient`, `AiStructuredExecutor`, `MonthlySummaryGrounder`, `AiProposalService`, 4-step `AgentService` exist. Missing: persistent multi-turn history (`ai_conversations`), project/job/goal read tools in agent, JSON parse retry inside `AgentService`, intent-aware offline fallback, live Gemini API test. |
| 6 | Security & Privacy | 10% | 88% | 65% | **7.5** | 2.5 | BCrypt, HttpOnly JWT, `CurrentUser.id()` isolation (`TwoUserIsolationTest`), AES-256-GCM PATs, magic-byte upload checks, headers, rate limiters. Gaps: CSRF disabled with `SameSite=None` cross-site cookies; unbounded in-memory rate-limit maps. |
| 7 | Testing & Quality Assurance | 10% | — | — | **5.8** | 4.2 | Backend `98/98` (79.1% lines, 52.1% branches); Frontend `6/6`; CI workflow exists. Gaps: no real DB / Testcontainers tests, thin frontend coverage, no ESLint, no E2E suite. |
| 8 | Deployment & Infrastructure | 10% | 85% | 0% | **4.0** | 6.0 | Blueprints exist (`render.yaml`, `vercel.json`, `Dockerfile`, `docker-compose.yml`), **not executed/deployed**; Render screenshot disk is ephemeral. |
| 9 | Documentation | 5% | — | — | **4.0** | 1.0 | Strong `README.md`, `PROJECT_CONTEXT.md`, `docs/*.md`. Needed formal audit, roadmap/tracker, and Windows `npm.cmd` / `D:\` toolchain guidance. |
| **Total** | | **100%** | **89.0%** | **46.5%** | **62.2** | **37.8** | |

---

## 3. Verified Tech Stack & Local Environment Reality

Verified directly from [backend/pom.xml](../backend/pom.xml), [frontend/package.json](../frontend/package.json), and local command execution on 2026-11-30:

| Component | Declared / Actual Version | Local Machine Status |
| --- | --- | --- |
| Java | Target `17` in `pom.xml`; local JDK `24.0.2` (`D:\Program Files\Java\jdk-24`) | Installed on `D:\`, **missing from Windows `PATH` & `JAVA_HOME`** |
| Maven | `3.9.11` (`D:\Program Files\apache-maven-3.9.11`) | Installed on `D:\`, **missing from Windows `PATH`** |
| Spring Boot | `4.2.0` (`spring-boot-starter-parent`) | Verified via `mvn -B test` (`98/98` passed) |
| Node.js / npm | Node `v22.20.0`, npm `10.9.3` (`D:\Program Files\nodejs`) | Installed on `D:\`, **missing from `PATH`**; PowerShell blocks `npm.ps1` (`npm.cmd` works) |
| React / Vite / Tailwind | React `18.3.1`, React Router `7.1.1`, Vite `7.3.8`, Tailwind `3.4.17` | Verified via `npm.cmd test` (`6/6`) and `npm.cmd run build` (`817` modules) |
| MySQL 8.0 | Binary at `D:\Program Files\MySQL\MySQL Server 8.0` | **Blocked**: `mysqld.exe` exits `-1073741515` (`STATUS_DLL_NOT_FOUND`), no MySQL Windows service on `C:\`, port `3306` closed |
| Docker | `D:\Program Files\Docker` is empty; `docker` CLI absent | **Not installed** on current Windows OS |

---

## 4. Detailed Audit by Area (A–O)

### A. Backend Architecture & Implementation (`IMPLEMENTED BUT NOT FULLY VERIFIED`)
- **Strengths**: Clean domain package separation (`auth`, `user`, `planner`, `coding`, `github`, `project`, `job`, `progress`, `report`, `ai`, `security`, `common`, `config`); 15 REST controllers delegating cleanly to services; uniform `ApiErrorResponse` via `GlobalExceptionHandler`; centralized `ProgressCalculator`.
- **Defects Identified**:
  1. `AgentService.runAgent`, `DailyRecommendationService.getDailyRecommendation`, `JdAnalysisService.analyze`, `MonthlySummaryService.generateMonthlySummary`, `ReportService.regenerateReport`, `GitHubService.connect`, and `GitHubService.syncForUser` hold `@Transactional` DB connections open during external HTTP calls to Gemini/GitHub (risks exhausting `maximum-pool-size: 5` in `application-prod.yml`).
  2. `GitHubService.connect` (line 100) checks `"RATE_LIMITED".equals(ex.getCode())` instead of `"GITHUB_RATE_LIMITED"`.
  3. `SearchService.search` (line 105) produces `"null practice"` when `codingActivity.problemTitle` and `topic` are both null/blank.
  4. `ProjectController.toggleMilestoneComplete` (line 114) omits `@Valid` on `MilestoneCompleteRequest`.
  5. Spring startup logs `UserDetailsServiceAutoConfiguration` warning generating an unused default password.

### B. Frontend Architecture & Implementation (`IMPLEMENTED BUT NOT FULLY VERIFIED`)
- **Strengths**: Clean React 18 + React Router v7 structure with `React.lazy` code splitting (`App.jsx`), centralized CSS tokens (`tokens.css`), `AuthContext`, `AppShell` with offline & demo banners, `CommandPalette` (`Ctrl/Cmd+K`), `useReminders`, `useAiInbox`, and `ErrorBanner` retry handling.
- **Gaps**: No ESLint configuration/script; only 6 RTL tests across 4 files; `DashboardPage` skeleton uses `xl:col-span-${span}` string interpolation (works only because `xl:col-span-3` exists elsewhere).

### C. Frontend–Backend Integration (`PARTIALLY VERIFIED — STATIC ONLY`)
- `frontend/src/api/client.js` (616 lines) uses `VITE_API_URL` (`http://localhost:8080`), `credentials: 'include'`, `FormData` upload for screenshots, and structured `ApiError` parsing.
- Search deep-links (`/app/planner/daily?date=...`, `/app/projects/:id`, `/app/projects?tab=applications&jobId=...`) match frontend route/query handlers in `DailyPlannerPage.jsx`, `ProjectsPage.jsx`, and `JobApplicationsSection.jsx`.
- **Gap**: Zero live runtime verification with browser + Spring Boot + MySQL running together.

### D. Database & Persistence (`IMPLEMENTED IN SQL — NOT VERIFIED AT RUNTIME`)
- Flyway `V1`–`V12` define 21 InnoDB `utf8mb4` tables with UTC `DATETIME(6)` columns, `user_id` foreign keys (`ON DELETE CASCADE`), and composite indexes (`V12`).
- **Critical Gap**: No MySQL 8 or Testcontainers execution has verified that `V1`–`V12` apply cleanly or that Hibernate `ddl-auto: validate` passes against the migrated schema.

### E. AI Architecture & Capabilities (`PARTIALLY IMPLEMENTED / MOCK-VERIFIED`)
- **Implemented**: `LlmClient` abstraction + `GeminiLlmClient` (`gemini-3.5-flash-lite` default), `AiStructuredExecutor` (JSON schema + 1 validation retry + rule fallback), `MonthlySummaryGrounder` (numeric grounding check), `RuleRecommendationEngine`, `RuleJdAnalyzer`, `AiProposalService` (proposal-only `ai_proposals` Approval Inbox), and bounded 4-step `AgentService` + `AgentToolRegistry` (5 tools, blocks `userId` injection).
- **Limitations**: Single-turn stateless `AgentService` (no persistent `ai_conversations` table); `AgentService` exits loop immediately on first JSON parse failure instead of retrying once; agent lacks read tools for Projects/Milestones, Job Applications/Follow-ups, Skills, and Goals; offline fallback runs fixed 3 tools ignoring user prompt; live Gemini API untested.

### F. Authentication & Authorization (`IMPLEMENTED BUT NOT FULLY VERIFIED`)
- BCrypt registration/login (email or phone), `HttpOnly` HS256 JWT cookies (`30m` default / `7d` Remember Me), `CurrentUser.id()` enforced in controllers/services, `DemoReadOnlyFilter` blocking non-GET writes for `DEMO` role, `AuthRateLimitFilter` on login/register.
- Verified with mocked repositories (`AuthIntegrationTest`, `TwoUserIsolationTest`, `DemoReadOnlyFilterTest`), not yet against real MySQL persistence.

### G. Security (`IMPLEMENTED WITH HARDENING GAPS`)
- **Strong**: No secrets in repo, AES-256-GCM GitHub PAT encryption, magic-byte + 2 MB upload validation outside web root, `UrlValidationUtil` scheme validation, `nosniff`/`DENY`/`Referrer-Policy` headers, uniform `ApiErrorResponse` without stack traces.
- **Gaps**:
  1. CSRF disabled while production cross-domain setup uses `JWT_COOKIE_SAME_SITE=None; Secure=true`. Endpoints accepting simple/no-body `POST` requests (e.g. `POST /api/ai/proposals/{id}/approve`, `POST /api/github/sync`, `POST /api/projects/{id}/media/upload`) lack CSRF token or custom-header (`X-Requested-With` / Origin) defense-in-depth.
  2. `AuthRateLimitFilter` and `AiRateLimitFilter` store entries in unbounded in-memory `ConcurrentHashMap`s without stale-entry eviction.

### H. External Integrations (`IMPLEMENTED — MOCK-VERIFIED ONLY`)
- **GitHub REST v2022-11-28** (`GitHubClient`, `GitHubService`, `GitHubSyncScheduler`): Conditional `ETag` sync, `(user_id, external_event_id)` deduplication, rate-limit header parsing. Verified only via mocked `HttpClient`; live GitHub API not verified here.
- **Gemini REST API** (`GeminiLlmClient`): Verified only via mocked `HttpClient`/`LlmClient`; live Gemini key not configured/tested.

### I. Automated Testing (`PARTIAL`)
- Backend: `98` tests passing (`0` fail, `0` skip) across `32` classes; JaCoCo `79.1%` lines (`5305/6708`), `52.1%` branches (`1284/2463`). Lowest covered packages: `com.pathpilot.project` (`66.2%`), `com.pathpilot.github` (`67.0%`), `com.pathpilot.job` (`72.7%`).
- Frontend: `6` tests passing across `4` files (`PracticeFormModal`, `ActivityChartAndRing`, `CommandPalette`, `SidebarPlannerDropdown`).

### J. UI/UX, Accessibility & Responsive Behavior (`IMPLEMENTED — PARTIALLY VERIFIED`)
- Skip-to-content link, `role="img"` / `aria-label` on charts & rings, focus restoration & Escape/backdrop handling in `Modal`, tabular numerals, print stylesheet on `MonthlyReportPage`, responsive sidebar drawer & mobile tabs. Needs live responsive & keyboard walkthrough across all pages.

### K. Performance & Reliability (`PARTIALLY IMPLEMENTED`)
- `V12` composite indexes, batched project/goal queries, `React.lazy` route splitting, `AiCacheService`, `open-in-view: false`.
- Reliability defect: holding `@Transactional` across external LLM/GitHub HTTP calls; unbounded rate-limiter maps; `SearchService` in-memory scan across full user tables.

### L. Documentation (`STRONG — NEEDS ROADMAP & WINDOWS ENV UPDATES`)
- `README.md`, `PROJECT_CONTEXT.md`, `PROGRESS.md`, `docs/ai.md`, `docs/api.md`, `docs/erd.md`, `docs/interview.md` are thorough and honest. Added/updating `docs/audit.md`, `docs/roadmap.md`, `PROGRESS.md`, and `README.md` Windows `npm.cmd` / `D:\` guidance.

### M & N. Deployment Readiness & Cloud Infrastructure (`BLUEPRINTS READY — UNVERIFIED / BLOCKED ON LIVE DB & SECRETS`)
- Blueprints: `render.yaml` (Render Docker free tier), `frontend/vercel.json` + `_redirects` (Vercel/Netlify), `docker-compose.yml` (local MySQL + Backend), `.github/workflows/ci.yml`.
- **Recommendation**: **Do NOT deploy to public cloud yet** until: (1) transaction/rate-limit/CSRF hardening fixes are applied, (2) Flyway `V1`–`V12` + Hibernate `validate` pass against a real MySQL 8 database, and (3) local full-stack smoke test succeeds.
- **Minimal Safe Deployment Architecture**:
  - **Database**: TiDB Cloud Starter (MySQL 8-compatible serverless TLS) or Aiven MySQL.
  - **Backend**: Render Docker Web Service (`backend/Dockerfile`, `SPRING_PROFILES_ACTIVE=prod,demo` or `prod`, `CORS_ALLOWED_ORIGINS`, `JWT_COOKIE_SECURE=true`, `JWT_COOKIE_SAME_SITE=None`).
  - **Frontend**: Vercel (`frontend/`, `VITE_API_URL=https://<render-url>`).
  - **Known Limitation**: Local disk `UPLOADS_DIR=/app/uploads` is ephemeral on Render free tier — migrate screenshot uploads to Cloudflare R2 / AWS S3 before expecting uploaded project images to survive container restarts.

### O. Feature Classification Matrix

| Feature Area | Classification | Evidence |
| --- | --- | --- |
| Auth (Register, Login, Remember Me, Logout, Demo Read-Only) | `IMPLEMENTED BUT NOT FULLY VERIFIED` | `AuthController`, `AuthService`, `JwtService`, `DemoReadOnlyFilter`, `LoginPage.jsx`; `AuthIntegrationTest` & `DemoReadOnlyFilterTest` pass with mocked repos; live MySQL untested. |
| Global Search & Command Palette (`Ctrl+K`) | `IMPLEMENTED BUT NOT FULLY VERIFIED` | `SearchController`, `SearchService`, `CommandPalette.jsx`; `TwoUserIsolationTest` & `CommandPalette.test.jsx` pass; `null` topic string bug found in `SearchService`. |
| Dashboard & `ProgressCalculator` | `IMPLEMENTED BUT NOT FULLY VERIFIED` | `DashboardController/Service`, `ProgressCalculator`, `DashboardPage.jsx`; `ProgressCalculatorTest` & `DemoDashboardIntegrationTest` pass; live DB/browser untested. |
| Planners (Daily, Weekly, Monthly, Carry-Forward, Rest Days) | `IMPLEMENTED BUT NOT FULLY VERIFIED` | `TaskController`, `DailyLogController`, `GoalController`, `Daily/Weekly/MonthlyPlannerPage.jsx`; unit + mocked integration tests pass; live DB untested. |
| Reminders & Notification Settings | `IMPLEMENTED BUT NOT FULLY VERIFIED` | `ReminderController/Service`, `useReminders.js`, `SettingsPage.jsx`; `ReminderIntegrationTest` passes; browser notifications untested in live browser. |
| Coding Practice & Heatmap | `IMPLEMENTED BUT NOT FULLY VERIFIED` | `CodingController/Service`, `CodingActivityPage.jsx`; `CodingServiceTest` & `CodingGithubIntegrationTest` pass; live DB untested. |
| GitHub REST Sync & Encrypted PAT | `IMPLEMENTED BUT NOT FULLY VERIFIED` | `GitHubClient/Service/Scheduler`, `TokenEncryptionService`; mocked client tests pass; `"RATE_LIMITED"` typo in `connect()`; live GitHub API untested. |
| Projects, Milestones, Worklogs & Screenshot Uploads | `IMPLEMENTED BUT NOT FULLY VERIFIED` | `ProjectController/Service/MediaStorageService`, `ProjectsPage.jsx`; `ProjectIntegrationTest` passes; ephemeral disk in prod; missing `@Valid` on `MilestoneCompleteRequest`. |
| Job Applications, Follow-ups & Timeline | `IMPLEMENTED BUT NOT FULLY VERIFIED` | `JobController/Service`, `JobApplicationsSection.jsx`; `JobIntegrationTest` passes; live DB untested. |
| Monthly Reports & A4 PDF Print | `IMPLEMENTED BUT NOT FULLY VERIFIED` | `ReportController/Service`, `MonthEndReportScheduler`, `MonthlyReportPage.jsx`; `ReportServiceTest` & `ReportIntegrationTest` pass; live DB & print layout untested. |
| AI Recommendations, JD Analysis & Monthly Summary | `IMPLEMENTED BUT NOT FULLY VERIFIED` | `DailyRecommendationService`, `JdAnalysisService`, `MonthlySummaryService`, `AiStructuredExecutor`; mocked `LlmClient` tests pass; live Gemini untested. |
| AI Bounded Agent Mode & Approval Inbox | `PARTIALLY IMPLEMENTED` | `AgentService`, `AgentToolRegistry`, `AiProposalService`, `AgentAssistantModal.jsx`; works for 5 tools in single turn; lacks persistent chat history, project/job/goal tools, step retry, and live Gemini verification. |
| MySQL 8 & Flyway Migrations (`V1`–`V12`) | `BLOCKED` (Locally) / `UNVERIFIED` | SQL files written; local `mysqld.exe` fails (`-1073741515`) and Docker is absent; no live MySQL verification yet. |
| Cloud Deployment (TiDB + Render + Vercel) | `NOT IMPLEMENTED` (Blueprints Ready) | `render.yaml`, `vercel.json`, `application-prod.yml` exist; no cloud accounts/URLs provisioned or smoke-tested. |
