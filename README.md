# PathPilot

**Your daily command center for learning, coding, projects, and job applications.**

PathPilot is a full-stack career-execution tracker built with **Java 17 / Spring Boot 4.2**, **MySQL 8 (Flyway)**, and **React 19 / Vite / Tailwind CSS**. Instead of spreading daily study checklists, LeetCode practice logs, GitHub commit streaks, portfolio milestones, and job application follow-ups across separate spreadsheets and notes apps, PathPilot keeps them in one authenticated workspace with verified progress math, reproducible monthly reports, and human-approved AI assistance.

---

## Live Demo & Public Demo Safety

> Replace the placeholder links below once your chosen hosts are live.

- **Frontend App**: `https://<your-vercel-or-netlify-url>`
- **Backend Health Check**: `https://<your-render-or-railway-url>/api/health`
- **Public Demo Credentials** *(active only when Spring profile `demo` is enabled)*:
  - Email: `demo@pathpilot.local`
  - Password: `DemoUser123`
- **Demo Safety Controls**:
  - Seeded by [`DemoDataSeeder`](backend/src/main/java/com/pathpilot/progress/DemoDataSeeder.java) using clearly labelled fictional `(DEMO)` projects, tasks, coding logs, and job applications — **zero personal phone numbers, real applications, or private API keys**.
  - Enforced read-only at the security filter boundary by [`DemoReadOnlyFilter`](backend/src/main/java/com/pathpilot/security/DemoReadOnlyFilter.java) (`403 DEMO_READ_ONLY` on mutating endpoints), phone masked in [`AuthService`](backend/src/main/java/com/pathpilot/auth/AuthService.java), and marked globally with a **"Demo data"** banner in [`AppShell`](frontend/src/layouts/AppShell.jsx).

---

## Features by Page

1. **Dashboard (`/`)** — [`DashboardPage`](frontend/src/pages/DashboardPage.jsx)
   - Personal greeting banner, **Today's Completion Ring**, interactive **Today's Focus** task checkboxes, and **4 Category Progress Bars** (`Learning`, `Practice`, `Projects`, `Applications`) calculated server-side by [`ProgressCalculator`](backend/src/main/java/com/pathpilot/progress/ProgressCalculator.java).
   - **Global Command Palette (`Ctrl/Cmd + K`)** — [`CommandPalette`](frontend/src/components/CommandPalette.jsx) searches tasks, projects, job applications, coding logs (`/api/search`), and quick page/AI actions with full keyboard navigation.
   - **Coding Streak** card combining manual practice logs + GitHub events, **Active Project** progress bar, **Recent Job Applications**, and an AI **Next Best Action** card with one-click fallback.
2. **Planners (`/planner`, `/planner/daily`, `/planner/weekly`, `/planner/monthly`)** — [`DailyPlannerPage`](frontend/src/pages/DailyPlannerPage.jsx), [`WeeklyPlannerPage`](frontend/src/pages/WeeklyPlannerPage.jsx), [`MonthlyPlannerPage`](frontend/src/pages/MonthlyPlannerPage.jsx)
   - Daily checklist with priority badges, quick status cycling (`TODO` -> `DONE`), carry-forward modal for unfinished tasks, and per-task reminder scheduling + browser notification alerts.
   - Daily learning log with editable topic/hours and timestamped [`RecordHistory`](backend/src/main/java/com/pathpilot/planner/RecordHistory.java) audit trail.
   - Weekly goals + weekly reflection notes, and a monthly day-by-day completion calendar.
3. **Coding & GitHub Activity (`/coding`)** — [`CodingActivityPage`](frontend/src/pages/CodingActivityPage.jsx)
   - Log structured coding sessions (platform, problem/topic, difficulty, solved count, duration, notes) + filterable history.
   - Connect a GitHub handle and optional encrypted Personal Access Token (`AES-GCM`) via [`GitHubService`](backend/src/main/java/com/pathpilot/github/GitHubService.java) for automatic/manual commit, PR, and review syncing.
   - Combined GitHub + coding heatmap with click-to-inspect daily breakdown drawer and LeetCode/Codeforces profile quick links.
4. **Projects & Jobs (`/projects`)** — [`ProjectsPage`](frontend/src/pages/ProjectsPage.jsx)
   - Manage portfolio projects with weighted milestones, chronological worklogs, validated local cover/screenshot uploads, and live/repo link validation.
   - Track job applications (`SAVED`, `APPLIED`, `OA`, `INTERVIEW`, `OFFER`, `REJECTED`), follow-up reminders, immutable status history, and **AI Job Description Gap Analysis** (matches missing skills against your real profile + proposes study tasks for approval).
5. **Monthly Report & Settings (`/reports`, `/settings`)** — [`MonthlyReportPage`](frontend/src/pages/MonthlyReportPage.jsx), [`SettingsPage`](frontend/src/pages/SettingsPage.jsx)
   - Generates and persists immutable [`MonthlyReport`](backend/src/main/java/com/pathpilot/report/MonthlyReport.java) JSON snapshots with month-over-month deltas, customizable skill targets, print/PDF export layout, and AI-grounded executive narratives with deterministic fallback.
   - Profile/timezone updates, task reminder sound & timing preferences, and clear notification status.

---

## Tech Stack

| Layer | Technologies |
| --- | --- |
| **Frontend** | React 19, React Router 7, Vite 7, Tailwind CSS, Lucide Icons, Vitest + React Testing Library |
| **Backend** | Java 17, Spring Boot 4.2.0, Spring Security 7, Spring Data JPA / Hibernate, SpringDoc OpenAPI (local profile) |
| **Database & Migrations** | MySQL 8.0 (or TiDB Cloud MySQL-compatible), Flyway (`V1`–`V12`) |
| **Security** | BCrypt password hashing, HS256 JWT in `HttpOnly` cookies, AES-256-GCM token encryption, sliding-window rate limiters, strict CORS & security headers |
| **AI & Integrations** | Gemini REST client + deterministic rule-based fallback (`RuleRecommendationEngine`, `RuleJdAnalyzer`, `MonthlySummaryGrounder`), GitHub REST API v3 |
| **Quality & DevOps** | JUnit 5, MockMvc, JaCoCo, Docker multi-stage build, Docker Compose |

---

## Architecture Diagram

```mermaid
flowchart LR
  U[Browser / React 19 + Vite] -->|HTTPS JSON + HttpOnly JWT Cookie| SEC[Spring Security Filter Chain]
  SEC --> RL1[AuthRateLimitFilter]
  RL1 --> JWT[JwtAuthenticationFilter]
  JWT --> DEMO[DemoReadOnlyFilter]
  DEMO --> RL2[AiRateLimitFilter]
  RL2 --> API[REST Controllers]
  API --> SVC[Domain Services & ProgressCalculator]
  SVC --> DB[(MySQL 8 / Flyway V1-V12)]
  SVC --> GH[GitHubClient REST API]
  SVC --> AI[GeminiLlmClient / Rule Fallback]
  AI --> INBOX[AiProposal Approval Queue]
  INBOX -->|Explicit User Approval| SVC
```

---

## Database ERD & API Docs

- **Schema & ERD**: See [docs/erd.md](docs/erd.md) — **20 Flyway-managed tables** (`users`, `user_profiles`, `tasks`, `daily_logs`, `learning_records`, `record_history`, `goals`, `weekly_reviews`, `notification_preferences`, `coding_activities`, `connected_accounts`, `github_events`, `projects`, `project_milestones`, `project_worklogs`, `project_media`, `job_applications`, `job_followups`, `job_status_history`, `monthly_reports`, `ai_proposals`) with `user_id` ownership foreign keys, soft-delete timestamps, and query indexes in `V12__performance_indexes.sql`.
- **API Reference**: See [docs/api.md](docs/api.md) and [docs/ai.md](docs/ai.md).
- **Interactive Swagger UI** *(enabled when `local` profile is active)*: `http://localhost:8080/swagger-ui.html`

---

## Screenshots to Capture

Save PNG captures into `docs/screenshots/` after running the app locally or against your live demo URL:

| Filename | Page / State to Capture |
| --- | --- |
| `01-dashboard.png` | Dashboard with completion ring, category bars, streak, and AI suggestion |
| `02-daily-planner.png` | Daily Planner with tasks, learning log, and carry-forward / reminder modal |
| `03-coding-heatmap.png` | Coding & GitHub Activity page showing combined heatmap + day drawer |
| `04-projects-jobs.png` | Projects & Jobs page with weighted milestones and Job Detail / JD Analyzer drawer |
| `05-monthly-report.png` | Monthly Report snapshot with month-over-month deltas and AI narrative |
| `06-mobile-360.png` | Responsive mobile view (`360px`) showing collapsible sidebar drawer |

---

## Run Locally in 5 Steps

### Option A: Docker Compose (MySQL 8 + Backend) + Local Frontend

1. **Configure environment**:
   ```bash
   cp .env.example .env
   ```
2. **Start MySQL 8 and Spring Boot backend**:
   ```bash
   docker compose up --build -d
   ```
   Wait until `http://localhost:8080/api/health` returns `{"status":"UP"}`.
3. **Install frontend dependencies**:
   ```bash
   cd frontend && npm install
   ```
4. **Configure and start the frontend dev server**:
   ```bash
   cp .env.example .env
   npm run dev
   ```
5. **Open the app**: Visit `http://localhost:5173` (or `http://localhost:8080/swagger-ui.html` for local API docs).

### Option B: Run Backend Directly with Maven + Local MySQL 8

1. Create MySQL database `pathpilot` and copy `.env.example` -> `.env` with your local `DB_USERNAME` / `DB_PASSWORD`.
2. Verify Java 17+ and Maven 3.9+ are available (`java -version`, `mvn -version`).
3. Start the Spring Boot backend (`local,demo` profiles):
   ```bash
   cd backend
   mvn spring-boot:run "-Dspring-boot.run.profiles=local,demo"
   ```
4. Start the Vite frontend in another terminal:
   ```bash
   cd frontend
   npm install && npm run dev
   ```
5. Open `http://localhost:5173` and sign up or click **Demo User** (`demo@pathpilot.local` / `DemoUser123`).

---

## Environment Variables

### Backend (`.env` / Host Secret Store)

| Variable | Required | Default (local/prod) | Purpose |
| --- | --- | --- | --- |
| `SPRING_PROFILES_ACTIVE` | Yes | `local,demo` | Active profiles (`prod` or `prod,demo` in production) |
| `PORT` | PaaS sets | `8080` | HTTP server port |
| `DB_URL` | Prod / TLS | Derived from `DB_HOST`.. | Full JDBC URL (override for TLS cloud DBs like TiDB Cloud) |
| `DB_HOST` / `DB_PORT` / `DB_NAME` | If no `DB_URL` | `127.0.0.1` / `3306` / `pathpilot` | Fallback JDBC connection parts |
| `DB_USERNAME` / `DB_PASSWORD` | **Yes** | *(none in prod)* | MySQL credentials |
| `CORS_ALLOWED_ORIGINS` | **Yes in prod** | `http://localhost:5173` | Comma-separated frontend origin(s), no wildcard `*` |
| `JWT_SECRET` | **Yes** | *(none in prod)* | HS256 signing key (**>= 32 bytes**; fails fast on startup if weak) |
| `JWT_COOKIE_SECURE` | Prod `true` | `false` (local) / `true` (prod) | Marks auth cookie `Secure` (HTTPS only) |
| `JWT_COOKIE_SAME_SITE` | Cross-origin `None` | `Lax` (local) / `None` (prod) | `None` required when Vercel/Netlify calls Render/Railway |
| `GITHUB_TOKEN_ENCRYPTION_KEY` | Optional | Empty | 32-byte or Base64 AES-GCM key encrypting stored GitHub PATs |
| `LLM_PROVIDER` / `LLM_API_KEY` | Optional | `gemini` / empty | Blank key triggers deterministic rule-based AI fallbacks |
| `LLM_MODEL` / `LLM_BASE_URL` | Optional | `gemini-3.5-flash-lite` | Override LLM model or compatible endpoint |
| `AUTH_RATE_LIMIT_MAX` | Optional | `10` per `60s` | Per-IP login/register throttle |
| `AI_RATE_LIMIT_MAX` | Optional | `10` per `60s` | Per-user AI endpoint throttle |
| `UPLOADS_DIR` | Optional | `./uploads` (`/app/uploads` in Docker) | Project image upload storage directory |
| `SWAGGER_ENABLED` | Optional | `true` (local) / `false` (prod) | Keeps OpenAPI UI disabled in production |

### Frontend (`frontend/.env`)

| Variable | Required | Default | Purpose |
| --- | --- | --- | --- |
| `VITE_API_URL` | **Yes in prod** | `http://localhost:8080` | Base URL of Spring Boot API (uses Vite `/api` proxy in local dev) |

---

## Testing & Verification

```bash
# Backend unit + integration tests + JaCoCo coverage report
cd backend
mvn test
# Open backend/target/site/jacoco/index.html for line/branch coverage

# Frontend component tests (Vitest + React Testing Library)
cd frontend
npm test

# Production frontend bundle check
npm run build
```

Verified locally:
- Backend: **98 tests passing (0 failures, 0 errors, 0 skipped)** across **32 test suites** with JaCoCo (`79.1%` line coverage across `257` classes, including [`RateLimitFilterTest`](backend/src/test/java/com/pathpilot/security/RateLimitFilterTest.java), [`SearchServiceTest`](backend/src/test/java/com/pathpilot/common/SearchServiceTest.java), [`DemoReadOnlyFilterTest`](backend/src/test/java/com/pathpilot/security/DemoReadOnlyFilterTest.java), [`DemoDashboardIntegrationTest`](backend/src/test/java/com/pathpilot/progress/DemoDashboardIntegrationTest.java), and [`TwoUserIsolationTest`](backend/src/test/java/com/pathpilot/security/TwoUserIsolationTest.java)) plus clean executable JAR build (`mvn package`).
- Frontend: **6 Vitest / React Testing Library tests across 4 suites passing**, clean Vite production build (`817` modules + SPA rewrites `vercel.json` & `_redirects`), and Lighthouse `100` Accessibility score on `/login`.

---

## Security Notes

- **Password & Token Security**: BCrypt hashing for passwords, stateless HS256 JWT stored in `HttpOnly` cookies (never `localStorage`), optional AES-256-GCM encryption for stored GitHub tokens.
- **Strict Tenant Isolation**: User identity comes exclusively from the authenticated JWT principal (`@CurrentUser`), and all repositories filter queries by `userId`. Tested with automated cross-user [`TwoUserIsolationTest`](backend/src/test/java/com/pathpilot/security/TwoUserIsolationTest.java).
- **Abuse & Input Protection**: Sliding-window rate filters on `/api/auth/**` and `/api/ai/**`, Bean Validation on DTOs, HTTP URL scheme allowlisting (`UrlValidationUtil`), uploaded file MIME/extension/size checks, React auto-escaping against XSS, and parameterized JPA/Spring Data queries against SQL injection.
- **Safe Error Contract**: Standardized `ApiErrorResponse` JSON without stack traces or internal SQL details.

---

## AI Guardrails

- **No Silent Writes**: The AI agent (`AgentService`) creates pending `AiProposal` items inside the user's Approval Inbox; tasks, milestones, or goals are only committed when the user clicks **Approve** (`AiStructuredExecutor`).
- **Grounded Facts Only**: Monthly AI narratives pass through `MonthlySummaryGrounder`, which feeds real database metrics and enforces numeric verification; missing/unreachable LLM keys transparently fall back to rule-based engines (`RuleRecommendationEngine`, `RuleJdAnalyzer`).
- **Prompt & Quota Safety**: User text such as pasted job descriptions is truncated and delimited before LLM calls, and `/api/ai/**` requests are rate-limited per user (`10` req / `60s`) with short-lived caching (`AiCacheService`).

---

## Honest Limitations & Roadmap

### Current Limitations
- **Local Upload Storage**: Project images are saved to local disk (`UPLOADS_DIR`); on ephemeral free PaaS containers, uploaded images reset on redeploy unless moved to persistent volume or object storage (S3/R2).
- **Browser-Tab Reminders**: Task reminders trigger cleanly inside open browser tabs via the Web Notification API and toast alerts; background push notifications when all tabs are closed (Web Push / email) are not yet wired.
- **Single-Node Rate Limiting**: Sliding-window rate limiters (`ConcurrentHashMap`) work per JVM instance rather than sharing state via Redis.
- **Coding Profile Quick Links**: LeetCode and Codeforces links act as profile shortcuts (`ExternalProfilesCard`) rather than automated scrapers; coding counts come from manual logs + GitHub API syncing.

### Roadmap
- Persistent S3 / Cloudflare R2 object storage adapter for project uploads.
- Web Push / email digest delivery for task reminders and monthly PDF attachments.
- Redis-backed distributed rate limiting for horizontal backend scaling.

---

## Project Timeline

Built from **`2026-11-26`** through **`2026-11-29`** (17+ tracked commits from initial scaffold and Flyway schema through core modules, AI agent proposals, Phase 9A security/accessibility polish, and Phase 9B production readiness).

## Interview Prep

See [docs/interview.md](docs/interview.md) for architecture talking points, challenge breakdowns, and 25 code-grounded interview Q&As.
