# PathPilot — Technical Interview Notes

Reference guide grounded directly in the PathPilot codebase (`backend/` and `frontend/`).

---

## 1. One-Minute Pitch

> "I built **PathPilot**, a full-stack career-execution tracker for students and developers using Java 17, Spring Boot 4.2, MySQL 8 with Flyway, and React 19 with Tailwind CSS. Most people track daily study tasks, LeetCode practice, GitHub activity, portfolio projects, and job applications in five disconnected apps, so they don't know whether their effort is actually paying off. PathPilot puts all five workflows in one authenticated workspace with verified server-side progress math, immutable monthly report snapshots, and an AI assistant guarded by an explicit human approval queue and deterministic rule-based fallbacks. On the engineering side, I focused heavily on tenant isolation (`HttpOnly` JWT + user-scoped queries), AES-GCM encryption for stored GitHub tokens, rate limiting, and clean deployment with Docker and Spring profiles."

---

## 2. The Problem It Solves

Preparing for software engineering roles fails in two places: **visibility** (spreadsheets go stale and don't connect daily study to long-term output) and **accountability** (self-reporting hides rescheduled tasks and dry weeks). PathPilot ties daily execution (`tasks`, `daily_logs`, `coding_activities`) directly to measurable outputs (`projects`, `github_events`, `job_applications`) and captures end-of-month snapshots (`monthly_reports`) so progress comparisons stay honest and reproducible.

---

## 3. Why Java & Spring Boot

- **Strong static typing and domain boundaries**: Controllers, DTO records (`backend/src/main/java/com/pathpilot/*/dto/`), services, and JPA entities enforce request/response contracts at compile time.
- **Mature security filter chain**: Spring Security 7 lets me enforce authentication, CORS, rate limiting (`AuthRateLimitFilter`, `AiRateLimitFilter`), and demo read-only protection (`DemoReadOnlyFilter`) consistently before any controller executes.
- **Database discipline**: Spring Data JPA (`spring.jpa.hibernate.ddl-auto: validate`) paired with **Flyway** (`V1__init.sql` through `V12__performance_indexes.sql`) guarantees code and MySQL schema stay locked in sync.
- **Built-in scheduling & validation**: `@Scheduled` jobs (`GitHubSyncScheduler`, `MonthEndReportScheduler`) and Jakarta Bean Validation run cleanly out of the box.

---

## 4. How React Talks to the Backend

1. Every frontend HTTP call goes through a single helper `apiRequest` in [`frontend/src/api/client.js`](../frontend/src/api/client.js).
2. Requests use `credentials: 'include'` so the browser automatically sends the `HttpOnly` JWT cookie (`pathpilot_token`) without JavaScript ever touching the raw token.
3. In local dev, Vite proxies `/api` to `localhost:8080`; in production, `client.js` prepends `VITE_API_URL` (`frontend/src/config/app.js`).
4. Errors from [`GlobalExceptionHandler`](../backend/src/main/java/com/pathpilot/common/GlobalExceptionHandler.java) always share one JSON contract (`ApiErrorResponse`: `timestamp`, `status`, `code`, `message`, `fieldErrors`), which `apiRequest` turns into an `ApiError` rendered cleanly by `ErrorBanner` and retry buttons on every page.
5. [`AuthContext`](../frontend/src/context/AuthContext.jsx) calls `GET /api/auth/me` on mount to hydrate auth state cleanly after page refreshes, and [`RouteGuards`](../frontend/src/components/RouteGuards.jsx) redirects unauthenticated visitors to `/login`.

---

## 5. Database Design & Evolution

- **12 versioned Flyway migrations** (`backend/src/main/resources/db/migration/V1__init.sql` to `V12__performance_indexes.sql`) covering **20 tables** documented in [`docs/erd.md`](erd.md).
- **Strict multi-tenant ownership**: Every user-owned table stores `user_id BIGINT NOT NULL` with a foreign key to `users(id)` and composite indexes keyed by `user_id` + filter columns (e.g., `idx_tasks_user_deleted_date`, `idx_coding_user_deleted_date` added in `V12__performance_indexes.sql`).
- **Soft deletes & auditability**: Core tables use `deleted_at_utc` for recoverable/consistent filtering, `record_history` tracks edits to daily learning logs, and `job_status_history` tracks stage changes across the hiring funnel.
- **No Hibernate N+1 surprises**: `spring.jpa.open-in-view: false` is enforced in `application.yml`, keeping query boundaries inside `@Transactional` service methods.

---

## 6. Authentication & Security Architecture

- **Password hashing**: `BCryptPasswordEncoder` in [`SecurityConfig`](../backend/src/main/java/com/pathpilot/config/SecurityConfig.java).
- **Stateless JWT in HttpOnly cookies**: [`JwtService`](../backend/src/main/java/com/pathpilot/security/JwtService.java) signs HS256 tokens using Java's `Mac` (`HmacSHA256`) and constant-time signature comparison (`MessageDigest.isEqual`), failing fast at startup if `JWT_SECRET` is under 32 bytes.
- **Filter order** (`SecurityConfig`):
  1. `AuthRateLimitFilter` — limits login/register attempts per client IP.
  2. `JwtAuthenticationFilter` — extracts and validates the `pathpilot_token` cookie, populating `AuthUserPrincipal`.
  3. `DemoReadOnlyFilter` — blocks mutations (`403 DEMO_READ_ONLY`) when role is `DEMO` or email is `demo@pathpilot.local`.
  4. `AiRateLimitFilter` — sliding-window per-user limit on `/api/ai/**` and report regeneration.
- **Zero trust in client IDs**: Controllers inject `@CurrentUser AuthUserPrincipal`, and services pass `user.userId()` into every repository call. Verified end-to-end by [`TwoUserIsolationTest`](../backend/src/test/java/com/pathpilot/security/TwoUserIsolationTest.java).
- **Safe URL & file handling**: [`UrlValidationUtil`](../backend/src/main/java/com/pathpilot/common/UrlValidationUtil.java) rejects non-`http`/`https` schemes (`javascript:` XSS prevention), and [`ProjectMediaStorageService`](../backend/src/main/java/com/pathpilot/project/ProjectMediaStorageService.java) validates file size, MIME type, and extensions before writing outside the web root.

---

## 7. GitHub Integration

- Implemented in [`GitHubController`](../backend/src/main/java/com/pathpilot/github/GitHubController.java), [`GitHubService`](../backend/src/main/java/com/pathpilot/github/GitHubService.java), [`GitHubClient`](../backend/src/main/java/com/pathpilot/github/GitHubClient.java), and [`GitHubSyncScheduler`](../backend/src/main/java/com/pathpilot/github/GitHubSyncScheduler.java).
- Optional GitHub Personal Access Tokens are encrypted at rest with AES-GCM via [`TokenEncryptionService`](../backend/src/main/java/com/pathpilot/security/TokenEncryptionService.java) before saving into `connected_accounts` (raw tokens are never returned in API responses).
- Events (commits, PRs, issues) normalize into `github_events` and blend with manual `coding_activities` inside `CodingService` and `DashboardService` so streaks reflect real work without inflating counts.

---

## 8. AI Workflow & Guardrails

- **Two-step human-in-the-loop agent**: [`AgentService`](../backend/src/main/java/com/pathpilot/ai/AgentService.java) delegates to Gemini (`GeminiLlmClient`) with strict tool definitions (`AgentToolRegistry`), validates payloads (`AiStructuredExecutor`), and persists **`PENDING` proposals** in `ai_proposals` (`AiProposalService`). Nothing writes to tasks, goals, or projects until the user clicks **Approve**.
- **Always works offline / without keys**: If `LLM_API_KEY` is blank, invalid, or times out, PathPilot switches seamlessly to deterministic rule engines: [`RuleRecommendationEngine`](../backend/src/main/java/com/pathpilot/ai/RuleRecommendationEngine.java), [`RuleJdAnalyzer`](../backend/src/main/java/com/pathpilot/ai/RuleJdAnalyzer.java), and [`MonthlySummaryGrounder`](../backend/src/main/java/com/pathpilot/ai/MonthlySummaryGrounder.java).
- **Grounding & caching**: `MonthlySummaryGrounder` attaches real calculated stats so summaries cannot fabricate streaks/rates, while [`AiCacheService`](../backend/src/main/java/com/pathpilot/ai/AiCacheService.java) avoids redundant calls.

---

## 9. Reminders & Limits

- **Task Reminders**: [`ReminderController`](../backend/src/main/java/com/pathpilot/planner/ReminderController.java), [`ReminderService`](../backend/src/main/java/com/pathpilot/planner/ReminderService.java), and [`ReminderTimeCalculator`](../backend/src/main/java/com/pathpilot/planner/ReminderTimeCalculator.java) evaluate due reminders against user timezone and `notification_preferences` (default reminder time, lead minutes, sound). [`useReminders`](../frontend/src/hooks/useReminders.js) polls while authenticated and triggers browser Notification API + in-app toast actions (`Done`, `Snooze 15m`).
- **Rate Limits**: Sliding-window deques synchronized per key in [`AuthRateLimitFilter`](../backend/src/main/java/com/pathpilot/security/AuthRateLimitFilter.java) (`10` req / `60s` per IP on auth) and [`AiRateLimitFilter`](../backend/src/main/java/com/pathpilot/ai/AiRateLimitFilter.java) (`10` req / `60s` per user on AI endpoints), returning standard `429` JSON + `Retry-After` header.

---

## 10. Reports & Reproducibility

- **Why snapshots instead of live queries?** If a user edits or deletes old tasks months later, live SQL aggregation would rewrite history. [`ReportService`](../backend/src/main/java/com/pathpilot/report/ReportService.java) computes metrics via [`ProgressCalculator`](../backend/src/main/java/com/pathpilot/progress/ProgressCalculator.java) and [`PeriodProgressService`](../backend/src/main/java/com/pathpilot/progress/PeriodProgressService.java) and persists a versioned JSON snapshot inside [`MonthlyReport`](../backend/src/main/java/com/pathpilot/report/MonthlyReport.java), automatically finalized at month-end by [`MonthEndReportScheduler`](../backend/src/main/java/com/pathpilot/report/MonthEndReportScheduler.java).
- Regenerating a snapshot explicitly recalculates from current records while preserving version metadata, and the UI offers print-ready CSS (`print:hidden`) for saving clean PDFs.

---

## 11. Three Challenges & How I Solved Them

1. **Challenge: Cross-domain `HttpOnly` cookie authentication between split frontend/backend hosts.**
   - *Problem*: Works on `localhost` with Vite proxy and `SameSite=Lax`, but breaks silently in production when `vercel.app` calls `onrender.com` across domains.
   - *Solution*: Externalized `JWT_COOKIE_SECURE` and `JWT_COOKIE_SAME_SITE` in `application.yml` / `application-prod.yml` (`SameSite=None; Secure=true` by default in `prod`, `Lax` locally), combined with explicit `CORS_ALLOWED_ORIGINS` (`allowCredentials=true`) in `SecurityConfig`.
2. **Challenge: Making AI useful without hallucinated stats or unwanted edits.**
   - *Problem*: Raw LLM output can fabricate completion rates or mutate user schedules without oversight.
   - *Solution*: Separated **read/propose** from **execute**. `AgentService` only queues `AiProposal` drafts for user approval in `ApprovalInboxModal`, `MonthlySummaryGrounder` injects server-computed metrics and validates narrative claims, and deterministic rule engines keep every AI card functional even when `LLM_API_KEY` is unset.
3. **Challenge: Preventing tenant leakage & public demo abuse without duplicating code per controller.**
   - *Problem*: Relying on manual checks per endpoint risks IDOR bugs, and exposing a public demo lets visitors wipe or spam demo records.
   - *Solution*: Bound user ID directly via `@CurrentUser` (`AuthUserPrincipal`) + user-scoped Spring Data methods (tested across every domain in `TwoUserIsolationTest`), and added a single `DemoReadOnlyFilter` + phone masking in `AuthService` so demo visitors can browse every chart safely without writing to the database.

---

## 12. What I Would Improve Next

1. Swap local disk `ProjectMediaStorageService` for pre-signed S3 / Cloudflare R2 uploads so containers stay stateless across PaaS restarts.
2. Move rate-limiting buckets from per-JVM `ConcurrentHashMap` to Redis so backend instances scale horizontally.
3. Add background Web Push / scheduled email digests in addition to active-tab reminders.
4. Add end-to-end Playwright smoke suite against an ephemeral Docker Compose test database in CI.

---

## 13. 25 Likely Interview Questions (Grounded in PathPilot Code)

1. **How does authentication work end-to-end when a user logs in?**  
   `AuthController.login` delegates to `AuthService.login`, verifies BCrypt hash via `PasswordEncoder.matches`, signs an HS256 JWT in `JwtService`, and attaches an `HttpOnly` cookie (`pathpilot_token`). Subsequent calls pass through `JwtAuthenticationFilter` which populates `SecurityContextHolder` with `AuthUserPrincipal`.
2. **Why store JWT in an `HttpOnly` cookie instead of `localStorage`?**  
   Any XSS bug can read `localStorage`, whereas `HttpOnly` prevents JavaScript (`document.cookie`) from reading the token (`AuthController` + `JwtAuthenticationFilter`).
3. **Why did you implement HMAC-SHA256 manually in `JwtService` instead of pulling a third-party JWT library?**  
   Java's built-in `javax.crypto.Mac` and `MessageDigest.isEqual` (constant-time verify) give zero external JWT CVEs/dependency bloat for a focused HS256 payload (`sub`, `email`, `role`, `iat`, `exp`) in `JwtService.java`.
4. **How do you prevent IDOR (User A accessing User B's tasks, jobs, or reports)?**  
   Every controller reads `@CurrentUser AuthUserPrincipal` (populated only from the signed JWT, never request body/query IDs), and every repository query filters by `userId` (e.g., `TaskRepository`, `JobApplicationRepository`, `MonthlyReportRepository`), verified by `TwoUserIsolationTest`.
5. **What happens if a production deploy forgets to set `JWT_SECRET` or uses a short secret?**  
   `JwtService`'s constructor checks `secret.getBytes(UTF_8).length >= 32` and throws `IllegalStateException` immediately at startup (fail-fast).
6. **How is the public demo account protected from vandalism or leaking PII?**  
   `DemoDataSeeder` creates `demo@pathpilot.local` with role `DEMO` and dummy phone `0000000000`; `AuthService.toDto` masks the phone, `DemoReadOnlyFilter` rejects non-auth `POST/PUT/PATCH/DELETE` with `403 DEMO_READ_ONLY`, and `AppShell.jsx` displays a `"Demo data"` banner.
7. **Why disable `spring.jpa.open-in-view` (`open-in-view: false`) in `application.yml`?**  
   Leaving Open Session in View enabled holds DB connections during JSON serialization and hides N+1 lazy queries. Disabling it forces services (`DashboardService`, `ProjectService`, `JobService`, `ReportService`) to fetch all needed data cleanly inside `@Transactional` boundaries.
8. **How did you avoid N+1 query bugs on pages with nested milestones or job followups?**  
   Services fetch user-scoped collections explicitly (and `V12__performance_indexes.sql` adds composite indexes on `user_id` + filter/sort columns) while keeping `open-in-view: false`, so unplanned lazy loads fail loudly during tests instead of silently hitting MySQL in production.
9. **How do Flyway and Hibernate interact in PathPilot?**  
   Flyway owns schema creation/evolution (`V1__init.sql` to `V12__performance_indexes.sql`), while Hibernate is configured with `ddl-auto: validate` in both `application.yml` and `application-prod.yml` so mismatched entity columns fail startup cleanly.
10. **How does `ProgressCalculator` compute completion rates and coding streaks?**  
    Pure deterministic helper (`ProgressCalculator.java`) using `BigDecimal` / rounded percentages (`completionRate` to 1 decimal place), counting consecutive active days across combined `coding_activities` and `github_events` without duplicating UI math on the frontend.
11. **What happens to rescheduled or carried-forward tasks in completion statistics?**  
    Rescheduled counts are tracked explicitly (`rescheduledCount` in `DashboardService` / `PeriodProgressService`) alongside `plannedCount` and `completedCount`, preventing silent inflation of completion rates.
12. **How do you store GitHub Personal Access Tokens safely?**  
    `TokenEncryptionService.java` encrypts tokens using `AES/GCM/NoPadding` with a random 12-byte IV per encryption before persisting to `connected_accounts`, and `GitHubService` only returns masked status flags in DTOs.
13. **What happens if the Gemini API key is missing, rate-limited, or returns malformed JSON?**  
    `DailyRecommendationService`, `JdAnalysisService`, and `MonthlySummaryService` catch unavailable/invalid `LlmClient` responses and immediately fall back to `RuleRecommendationEngine`, `RuleJdAnalyzer`, and structured grounded summaries (`MonthlySummaryGrounder`).
14. **How do you prevent the AI assistant from silently corrupting a user's planner?**  
    `AgentService` never writes directly to `tasks`, `goals`, or `projects`. Instead it creates `PENDING` `AiProposal` rows; only `AiProposalService.approve` -> `AiStructuredExecutor` commits changes after the user clicks Approve in `ApprovalInboxModal.jsx`.
15. **How do you mitigate prompt injection when analyzing pasted Job Descriptions?**  
    `JdAnalysisService` validates length, treats JD text strictly as untrusted data inside delimited sections, validates structured output schemas before returning, and enforces `AiRateLimitFilter`.
16. **How are file uploads validated against malicious files?**  
    `ProjectMediaStorageService` checks max size (`2 MB` in `AppProperties`), checks allowed MIME types/extensions for images, generates safe server-controlled filenames (never trusting client filenames for paths), and stores outside static web directories.
17. **How is XSS prevented when rendering user notes, task titles, or job descriptions?**  
    React escapes JSX text nodes by default (no `dangerouslySetInnerHTML`), and `UrlValidationUtil.java` / `frontend/src/utils/urlValidation.js` enforce `http:`/`https:` schemes on project/job/profile links so `javascript:` URLs cannot be rendered as clickable anchors.
18. **How does error handling work consistently across backend and frontend?**  
    `GlobalExceptionHandler` catches validation, domain (`ApiException`), and unexpected exceptions, mapping every error to `ApiErrorResponse` without stack traces; `frontend/src/api/client.js` parses this contract uniformly and pages render `ErrorBanner` with retry actions.
19. **How did you handle rate limiting and why put it in servlet filters?**  
    `AuthRateLimitFilter` and `AiRateLimitFilter` extend `OncePerRequestFilter` in `SecurityConfig` so abusive traffic is rejected (`429`) before hitting controllers or expensive AI/DB logic, using per-key sliding-window timestamps and returning `Retry-After`.
20. **Why are monthly reports saved as JSON snapshots (`MonthlyReport`)?**  
    Saving snapshots (`ReportService.java` + `MonthEndReportScheduler.java`) freezes point-in-time metrics and AI narratives so later task edits don't rewrite historical months, and month-over-month deltas remain reproducible.
21. **How does the frontend optimize bundle size and initial load time?**  
    Heavy/secondary pages (`CodingActivityPage`, `MonthlyReportPage`, `ProjectsPage`, etc.) are lazy-loaded via `React.lazy` + `Suspense` in `frontend/src/App.jsx`, verified via Vite's multi-chunk build (`vite.config.js`).
22. **How did you test accessibility and responsiveness?**  
    Keyboard focus rings (`index.css`), `aria-label` + text alternatives on `ProgressRing` and `ContributionHeatmap`, `prefers-reduced-motion`, tested in `ActivityChartAndRing.test.jsx` + `SidebarPlannerDropdown.test.jsx` + `PracticeFormModal.test.jsx`, and verified with headless Lighthouse (`100` Accessibility on `/login`).
23. **How do task reminders work without a heavy WebSocket or push server?**  
    `ReminderService` computes due tasks cleanly from UTC timestamps + user timezone (`ReminderTimeCalculator`), and `useReminders.js` polls on an interval while authenticated, alerting the user via `Toast` + Web Notification API with snooze/done actions.
24. **Why did you use React Testing Library + Vitest instead of testing implementation state?**  
    Tests in `frontend/src/test/` render real components (`PracticeFormModal`, `Sidebar`, `ProgressRing`, `ContributionHeatmap`), query accessible roles/labels, and assert rendered DOM state, catching regressions in form validation and accessibility attributes.
25. **How does PathPilot move cleanly from local dev to Docker or cloud PaaS?**  
    `application.yml` separates local defaults (`application-local.yml`) from strict production env overrides (`application-prod.yml`), `backend/Dockerfile` uses a multi-stage Temurin 17 JRE build with heap capped (`-XX:MaxRAMPercentage=70.0`) for 512 MB tiers, and `docker-compose.yml` wires MySQL 8 + Flyway + backend with health checks.
