# PathPilot — Master Development Roadmap & Task Tracker

> **Last Updated:** 2026-11-30  
> **Dependency Rule:** Stabilize backend hygiene, security, and live MySQL/Flyway verification **before** expanding advanced AI agent capabilities or deploying to cloud hosting.

---

## 1. Master Task Tracker

| ID | Area | Task | Horizon | Priority | Status | Evidence / Notes | Blocker |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `PP-001` | Docs & Audit | Complete project reassessment, weighted audit (`docs/audit.md`), and roadmap (`docs/roadmap.md`) | NOW | P0 | `DONE` | Verified 98 backend tests, 6 frontend tests, Vite build, and toolchain paths | — |
| `PP-002` | Backend | Release DB connections before external HTTP calls in AI (`AgentService`, `DailyRecommendationService`, `JdAnalysisService`, `MonthlySummaryService`), `ReportService.regenerateReport`, and `GitHubService` | NOW | P0 | `DONE` | Removed `@Transactional` from HTTP-calling orchestrators; verified with `101/101` tests | — |
| `PP-003` | Backend | Fix `GitHubService.connect` `"GITHUB_RATE_LIMITED"` code check, `SearchService` null-topic formatting, and `@Valid` on `ProjectController.toggleMilestoneComplete` | NOW | P0 | `DONE` | Fixed and verified via new tests in `GitHubServiceTest` & `SearchServiceTest` | — |
| `PP-004` | Security | Prune stale buckets in `AuthRateLimitFilter` & `AiRateLimitFilter`, key AI limiter by `userId`, and suppress `UserDetailsServiceAutoConfiguration` warning | NOW | P1 | `PARTIAL` | Extracted `SlidingWindowRateLimiter` with pruning (`SlidingWindowRateLimiterTest`) + `userId` keying; dev-password log warning remains low-priority | — |
| `PP-005` | Security | Add Origin/Referer or custom-header (`X-Requested-With`) CSRF defense for cookie-authenticated mutating endpoints when `SameSite=None` is used | NOW | P1 | `TODO` | Protects simple `POST`/multipart endpoints in cross-site prod | — |
| `PP-006` | Docs | Update `README.md` & `PROGRESS.md` with accurate Windows `D:\` / `npm.cmd` PowerShell notes and honest verification status | NOW | P1 | `DONE` | Updated `README.md` & `PROGRESS.md` with Windows notes & links | — |
| `PP-007` | Database | Install/repair local MySQL 8 (VC++ Redistributable + Windows service) or Docker Desktop; boot DB and verify Flyway `V1`–`V12` + Hibernate `validate` | NOW | P0 | `BLOCKED` | Requires user Windows installation (`mysqld.exe` exit `-1073741515`, no Docker) | User OS setup |
| `PP-008` | Database & Testing | Add MySQL/Testcontainers integration test profile verifying schema, constraints, user isolation, and persistence without mocking repositories | NEXT | P0 | `BLOCKED` | Depends on `PP-007` (Docker or local MySQL) | `PP-007` |
| `PP-009` | Frontend Quality | Add ESLint (`npm run lint`) to `frontend/package.json` and expand Vitest/RTL coverage for `LoginPage`, `AuthContext`, `DashboardPage`, `DailyPlannerPage`, `SettingsPage`, and AI modals | NEXT | P1 | `IN_PROGRESS` | Added `LoginPage.test.jsx` & `AiModals.test.jsx` (`10/10` RTL tests passing); ESLint + remaining page tests pending | — |
| `PP-010` | Integration & E2E | Boot backend (`local,demo`) + frontend (`5173`) + MySQL (`3306`) and run full end-to-end browser verification across all 12 core workflows | NEXT | P0 | `BLOCKED` | Depends on `PP-007` | `PP-007` |
| `PP-011` | CI/CD | Enhance `.github/workflows/ci.yml` with frontend `npm run lint`, JaCoCo coverage summary, and optional MySQL service container test job | NEXT | P1 | `TODO` | CI currently runs mocked tests + Vite build only | — |
| `PP-012` | AI Agent | Harden `AgentService`: 1 corrective JSON parse retry per step, intent-aware offline fallback, and new read tools (`listActiveProjects`, `listJobApplications`, `listGoalsAndSkills`) | LATER | P1 | `TODO` | Currently 5 tools, exits on first parse error | — |
| `PP-013` | AI Agent | Add persistent multi-turn agent conversation history (`V13__ai_conversations.sql`: `ai_conversations`, `ai_messages`) with user isolation & token/message windowing | LATER | P2 | `TODO` | Requires Flyway schema verification (`PP-007`) first | `PP-007` |
| `PP-014` | AI Verification | Verify live Gemini API (`LLM_API_KEY`) and live GitHub API sync against real accounts and document latency/quota behavior | LATER | P1 | `BLOCKED` | Requires user-supplied `LLM_API_KEY` in local `.env` | User API key |
| `PP-015` | Production Prep | Add S3/Cloudflare R2 storage adapter (keeping local filesystem adapter for dev) so uploaded project screenshots persist across Render restarts | LATER | P2 | `TODO` | Render free tier disk is ephemeral | — |
| `PP-016` | Deployment | Provision TiDB Cloud Starter DB, Render Docker Web Service, and Vercel Frontend; verify CORS, `SameSite=None` cookies, HTTPS, logs, and production smoke tests | LATER | P0 | `BLOCKED` | Requires `PP-005`, `PP-007`, `PP-010`, and user cloud accounts | User cloud accounts |
| `PP-017` | Future Vision | Career/Learning/Job Intelligence: personalized multi-week study roadmaps, spaced-repetition coding weak-topic planner, Web Push Service Worker reminders, Redis rate limiting | FUTURE | P3 | `TODO` | Build after production deployment is stable | `PP-016` |

---

## 2. Phased Roadmap Details

### NOW — Critical Stability, Security & Database Foundation

#### `PP-002` — Decouple DB Transactions from External HTTP Calls
- **Why required:** `AgentService`, `DailyRecommendationService`, `JdAnalysisService`, `MonthlySummaryService`, `ReportService.regenerateReport`, and `GitHubService` currently hold `@Transactional` JDBC connections open while waiting up to 15–60s on Gemini/GitHub HTTP calls. Under `application-prod.yml` (`maximum-pool-size: 5`), 5 concurrent AI/GitHub requests can exhaust the database pool.
- **Files involved:** `AgentService.java`, `DailyRecommendationService.java`, `JdAnalysisService.java`, `MonthlySummaryService.java`, `ReportService.java`, `GitHubService.java`.
- **Acceptance criteria:** External `LlmClient` and `GitHubClient` HTTP calls execute outside open JPA/JDBC transactions; database writes run in short explicit transactions (`TransactionTemplate` or dedicated transactional service methods).
- **Test requirements:** Existing `98` backend tests pass + verify transactional persistence behavior in service tests.

#### `PP-003` — Fix Verified Backend Bugs
- **Why required:** Fixes three concrete bugs caught in audit:
  1. `GitHubService.connect` checks `"RATE_LIMITED"` instead of `"GITHUB_RATE_LIMITED"`.
  2. `SearchService` returns `"null practice"` if `problemTitle` and `topic` are both empty.
  3. `ProjectController.toggleMilestoneComplete` lacks `@Valid`.
- **Files involved:** `GitHubService.java`, `SearchService.java`, `ProjectController.java`, `GitHubServiceTest.java`, `SearchServiceTest.java`.
- **Acceptance criteria:** Rate-limited connect records `RATE_LIMITED` status; null-topic coding activity falls back to `"Coding practice"`; invalid milestone payloads are validated uniformly.
- **Test requirements:** Unit tests covering each fix.

#### `PP-004` & `PP-005` — Security Hygiene & CSRF Defense-in-Depth
- **Why required:** Prevent unbounded memory growth in `AuthRateLimitFilter` / `AiRateLimitFilter`, eliminate `UserDetailsServiceAutoConfiguration` generated-password warning, and protect cookie-authenticated endpoints when `SameSite=None` is enabled in cross-origin production.
- **Files involved:** `AuthRateLimitFilter.java`, `AiRateLimitFilter.java`, `SecurityConfig.java`, `PathPilotApplication.java`, `frontend/src/api/client.js`, `RateLimitFilterTest.java`.
- **Acceptance criteria:** Expired rate-limit buckets are pruned; `SecurityConfig` validates `Origin`/`Referer` or a custom header on cookie-authenticated mutating requests without breaking legitimate SPA or MockMvc requests.
- **Test requirements:** `RateLimitFilterTest`, `AuthIntegrationTest`, and `SecurityConfig` tests pass.

#### `PP-007` — Local MySQL 8 / Docker Setup & Flyway Verification *(User Action Needed)*
- **Why required:** `V1`–`V12` and Hibernate `ddl-auto: validate` have never run against a real MySQL 8 instance on this machine.
- **Acceptance criteria:** MySQL 8 running on `127.0.0.1:3306`; `mvn spring-boot:run "-Dspring-boot.run.profiles=local,demo"` starts cleanly with `Flyway` applying all 12 migrations and `GET /api/health` returning `UP`.

---

### NEXT — Verification, Frontend Quality & CI Hardening

#### `PP-008` — Real Database Integration Tests
- **Why required:** Catch SQL dialect bugs, foreign-key cascade issues, and query mismatches automatically.
- **Acceptance criteria:** Integration tests execute Flyway `V1`–`V12` and core CRUD/isolation assertions against real MySQL (via Testcontainers when Docker is available or dedicated local test profile).

#### `PP-009` — Frontend Linting & Expanded Component/Flow Tests
- **Why required:** Only 6 frontend tests exist today and no ESLint check runs in CI.
- **Acceptance criteria:** `npm.cmd run lint` passes with zero errors; Vitest/RTL tests cover `LoginPage` validation & submission, `DashboardPage` focus toggle & empty states, `AgentAssistantModal`, `ApprovalInboxModal`, and `SettingsPage`.

#### `PP-010` & `PP-011` — Full-Stack E2E Smoke Test & CI Upgrade
- **Why required:** Verify all 12 user workflows (register -> login -> welcome -> dashboard -> planner -> coding -> projects -> jobs -> AI inbox/agent -> report -> settings -> logout -> unauthorized rejection) in a real browser, and run lint + MySQL-backed tests in GitHub Actions.

---

### LATER — AI Agent Evolution & Cloud Deployment

#### `PP-012` & `PP-013` — Intelligent Bounded Career Agent (`UNDERSTAND → ANALYZE → PLAN → SELECT TOOLS → EXECUTE → VERIFY → REPORT`)
- **Why required:** Elevate PathPilot's assistant from a stateless 5-tool loop into a context-aware career planner grounded across all user domains (tasks, coding, projects, milestones, jobs, goals, skills) with persistent multi-turn history (`ai_conversations` / `ai_messages`), corrective JSON retry, and strict approval-only writes.
- **Acceptance criteria:** Agent can inspect active projects/milestones, job applications/follow-ups, and weekly/monthly goals without ever accepting client/LLM `userId`; conversation history persists per user with safe context limits; destructive actions remain strictly gated by `ai_proposals`.

#### `PP-014`, `PP-015`, `PP-016` — Live Integrations, Persistent Media & Cloud Deployment
- Verify live Gemini + GitHub sync, optionally add S3/R2 screenshot storage, and deploy TiDB Cloud Starter + Render Docker + Vercel with verified production smoke tests.

---

### FUTURE VISION — Long-Term Career & Productivity Platform

- Personalized multi-week career & DSA study roadmaps adjusted automatically from completion rates and weak topics.
- Background Web Push (Service Worker) & email digest reminders.
- Redis-backed distributed rate limiting and AI response caching for horizontal scaling.
- Structured interview prep drills grounded in the user's own projects and target job descriptions.
