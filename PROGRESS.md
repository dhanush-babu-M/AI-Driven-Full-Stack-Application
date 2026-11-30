# PathPilot — Build Progress Checklist

> Legend: `[ ]` Todo | `[x] Done (YYYY-MM-DD)`  
> Update this file at the completion of each step/test gate.

---

## Phase 1: Foundation, Repo & Database Schema
- [x] Create `pathpilot/` repository folder structure with `.gitkeep` placeholders (2026-11-26)
- [x] Write `PROJECT_CONTEXT.md` and `PROGRESS.md` (2026-11-26)
- [x] Confirm LLM API direction (Google Gemini API via backend) & GitHub repository target (2026-11-26)
- [x] Create root/backend/frontend `.gitignore` files and `.env.example` templates (2026-11-26)
- [x] Document ERD (`docs/erd.md`) for all 18 tables (2026-11-26)
- [x] Initialize Spring Boot backend (`pom.xml`, `application.yml`, `application-local.yml`, `AppProperties`, `SecurityConfig`, `GlobalExceptionHandler`, Swagger UI, `/api/health`) (2026-11-26)
- [x] Create Flyway migration `V1__init.sql` for all 18 tables (UTC timestamps, `user_id` foreign keys, `(user_id, date)` indexes) (2026-11-26)
- [x] Initialize React + Vite + Tailwind frontend (`tokens.css`, `tailwind.config.js`, `app.js`, `client.js`, `AppShell`, `Sidebar`, `TopBar`, `PageHeader`, reusable components, placeholder routes, and `/api/health` card) (2026-11-26)
- [ ] **Phase 1 Test Gate**: Install local prerequisites (if missing), create `pathpilot` MySQL DB, run `mvn spring-boot:run` + `npm run dev`, and verify all acceptance checks + first GitHub push

## Phase 2: Authentication, User Profiles & Entry Screens
- [x] Backend password hashing with BCrypt (`users` + `user_profiles` with default `Asia/Kolkata` time zone + `V2__add_user_phone.sql`) (2026-11-26)
- [x] Backend registration, login, logout, and current-user endpoints (`/api/auth/*`) with Bean Validation and `UserDto` (2026-11-26)
- [x] Stateless JWT (`httpOnly` cookie) security filter + `CurrentUser.id()` helper ensuring `user_id` comes strictly from the security context (2026-11-26)
- [x] CORS configuration (known origins only), local-only Swagger profile guard, and per-IP rate limiting (429) on login & register (2026-11-26)
- [x] Frontend `AuthContext`, `apiFetch` (`credentials: 'include'`), and `Sidebar` real user display + logout (2026-11-26)
- [x] `/login` page (Login & Register side by side with a quote in the centre, client-side validation, wired to real auth API) (2026-11-26)
- [x] `/welcome` page (dark navy `#0B1220` intro animation, one-time `sessionStorage` flag, Skip + Esc/Enter, `prefers-reduced-motion`) (2026-11-26)
- [x] Auth-protected route wrappers (`ProtectedRoute` & `PublicOnlyRoute`), backend unit/integration tests, and `docs/api.md` (2026-11-26)
- [ ] **Phase 2 Test Gate**: Verify `mvn test`, register in browser -> MySQL `$2` BCrypt hash check, wrong password + 429 rate limit, `/app/dashboard` auth redirect, and Postman collection

## Phase 3: Core Architecture, Theme & Reusable UI Shell
- [x] Implement `ProgressCalculator` class (pure Java calculation contract + `ProgressCalculatorTest` unit tests) (2026-11-26)
- [x] Implement data source badge component (`MANUAL`, `IMPORTED`, `CALCULATED`, `AI`, `DEMO`, `RULE`) (2026-11-26)
- [x] Implement `"how is this calculated?"` tooltip component (2026-11-26)
- [x] Build circular progress ring component (`ProgressRing` + Dashboard empty-ring state) (2026-11-26)
- [x] Build responsive sidebar & updated `TopBar` (search UI, bell unread dot, user chip dropdown) (2026-11-26)
- [x] Build `/app/dashboard` (`DashboardPage`, `GET /api/progress/dashboard`, `DemoDataSeeder` under `demo` profile, responsive 12-col grid) (2026-11-26)
- [ ] **Phase 3 Test Gate**: Verify `mvn test`, new-account empty states vs `demo` profile seeded math, and responsive 360px/tablet/desktop layout

## Phase 4: Planner (Daily, Weekly, Monthly) & Dashboard
- [x] Backend CRUD APIs for `tasks`, `daily_logs`, `learning_records`, and `record_history` + `V4__planner_daily_fields.sql` (all scoped by `CurrentUser.id()`, soft-delete, carry-forward, reschedule link) (2026-11-26)
- [x] Support `"unrecorded"` vs. confirmed rest day vs. recorded day logic (`POST /api/daily-logs/{date}/rest-day`) (2026-11-26)
- [x] Sidebar Planner dropdown (smooth animation, chevron rotation, light-blue active child, filled-blue parent, auto-open) & `PlannerChooser` (`/app/planner`) (2026-11-26)
- [x] `/app/planner/daily` page (date controls, month calendar strip, Step 1 Chooser, task list + modal + 3-dot menu, Meal reminder card, Daily notes & Learned today, task history modal) (2026-11-26)
- [x] `/app/planner/weekly` page (`WeeklyPlannerPage`, goals, Mon–Sun day tabs, task list, summary tiles, collapsible weekly review) (2026-11-26)
- [x] `/app/planner/monthly` page (`MonthlyPlannerPage`, month calendar grid, monthly goals with `CALCULATED`/`MANUAL` badges, 4 overview rings + prev-month change chips, summary & milestones) (2026-11-26)
- [x] `/app/dashboard` page using `ProgressCalculator` and real saved records (2026-11-26)
- [x] Phase 4C Reminders & Notifications: `reminder_at_utc` calculation (`ZoneId` + lead time), `GET/PUT /api/notifications/preferences`, `GET /api/reminders/upcoming`, `useReminders` hook, TopBar bell list & unread count, Daily Planner `"Set Reminder"`, and `/app/settings` Notifications UI (2026-11-26)
- [ ] **Phase 4B/4C Test Gate**: Verify weekly/monthly planner math, 2-min breakfast reminder toast + browser notification, permission denied flow, and closed-tab honesty note

## Later / Future Enhancements
- [ ] Future: Web Push with a Service Worker and push service for background reminder delivery when PathPilot tabs are closed

## Phase 5: Coding Activity & GitHub Integration
- [x] Backend CRUD for `coding_activities` (manual logging + LeetCode/CodingBat profile links, `MANUAL` badge, `record_history` audit trail, `V7__coding_and_github_fields.sql`) (2026-11-26)
- [x] Backend `connected_accounts` (AES-GCM encrypted optional token) & official GitHub REST API v2022-11-28 sync into `github_events` (`IMPORTED` badge, `@Scheduled` twice-daily sync, `(user_id, external_event_id)` de-duplication, rate-limit handling) (2026-11-26)
- [x] `/app/coding` ("Developer Activity") page with Mon–Sun heatmap (`GitHub imported | Manual practice | Combined`), day drawer, External Profiles + repos card, Recharts activity summary, honest streaks, neutral inactive periods, rule banner, and practice table (2026-11-26)
- [ ] **Phase 5A Test Gate**: Verify empty states + "Log your first practice", log 3 practice entries on different days and verify heatmap/streak/summary/drawer, sync a public GitHub username twice without duplicates, verify rate-limit handling, and confirm no LeetCode/CodingBat import claims

## Phase 6: Projects & Job Applications
- [x] Backend CRUD for `projects`, `project_milestones`, `project_worklogs`, and `project_media` (`V8__projects_and_profile_settings.sql`, strict `CurrentUser.id()` filtering, status history in `record_history`, safe local screenshot upload outside web root) (2026-11-27)
- [x] Milestone-based project progress in `ProgressCalculator` (returns `null` when zero milestones, feeds Project cards and Dashboard Project Progress card) (2026-11-27)
- [x] Profile Links & Settings (`Portfolio`, `GitHub` username/URL, `LeetCode`, optional `LinkedIn` & `CodingBat` with `https://` validation, time zone dropdown, skills with Beginner/Working/Comfortable levels, target roles) + prominent 3 link pills on Dashboard & Projects page (2026-11-27)
- [x] `/app/projects` page (Page 4A: stacked `My Projects` + `Job Applications` placeholder on desktop, tabs on mobile, responsive cards, detail drawer with Overview/Milestones/Work Log/Media, work logs synced to Coding day drawer & Monthly progress) (2026-11-27)
- [x] **Phase 5B / Page 4A Test Gate**: Ran `mvn test` (51/51 passed) and `npm run build` (passed) (2026-11-27)
- [x] Backend CRUD for `job_applications`, `job_status_history`, and `job_followups` (`V9__job_applications_and_followups.sql`, strict `CurrentUser.id()` filtering, plain-text JD sanitization, date/URL validation, follow-up reminders in `ReminderService`, Monthly Planner `JOB_APPLICATIONS` goal count, Dashboard `Recent Job Applications` + `Upcoming Follow-ups`) (2026-11-27)
- [x] Full `Job Applications` section on `/app/projects` (`stats` strip, search/status/date filters, `View All` / pagination, inline status dropdown writing `job_status_history`, detail drawer with `Details` + Interview Prep Checklist / `Timeline` / `Notes` / disabled `"Analyse with AI"`, `Upcoming Follow-ups` card with amber overdue highlighting) (2026-11-27)
- [ ] **Phase 6 / Page 4B Test Gate**: Run `mvn test` and `npm run build`, add 3 applications with different statuses -> verify stats, dashboard, and timeline timestamps, set a follow-up for tomorrow -> verify Upcoming Follow-ups & reminder, and verify Monthly `JOB_APPLICATIONS` goal count matches applied rows in month

## Phase 7: Monthly Reports & Spring Scheduling
- [x] Backend reproducible `monthly_reports` snapshot engine (`ReportService`, `V11__monthly_report_snapshots.sql`, `ProgressCalculator` metrics, SHA-256 `source_hash` invalidation on raw edits, `"Updated just now"` + `lastRecomputedAtUtc`, per-technology `learning_targets_json`, `GET /api/reports/{yyyy-MM}`, `POST /api/reports/{yyyy-MM}/regenerate`, `GET /api/reports/{yyyy-MM}/export`, `PUT /api/reports/learning-targets`) (2026-11-29)
- [x] `@Scheduled` month-end snapshot job (`MonthEndReportScheduler` running hourly and closing finished month snapshots on the 1st day of the new month in each user's time zone) + rate-limited `/api/reports/{yyyy-MM}/regenerate` (2026-11-29)
- [x] `/app/reports` redirect & `/app/reports/:yearMonth` (`MonthlyReportPage` with 4 stat cards + prev-month chips, Learning Progress bars with target-gated %, Coding Practice manual donut, Projects Progress, Technologies Learned chips, AI Summary + rule fallback + Regenerate, Monthly Goals + Goals not completed, Learning mini calendar, Tasks summary, GitHub weekly commits, Follow-ups & Interviews, Suggested Next-Month Priorities, Formulas footnote, and A4 print stylesheet + Print / Save as PDF) (2026-11-29)
- [ ] **Phase 8 (Page 5) Test Gate**: Verify `mvn test` and `npm.cmd run build`, spot-check 5 report numbers against Planner/Coding/Jobs, edit a past learning record and verify report recomputation (`"Updated just now"`), verify empty no-data month & prev/next navigation, and test A4 Print / Save as PDF output

## Phase 8: AI Career Assistant (Proposal-Only)
- [x] Documented LLM provider comparison & implemented swappable `LlmClient` interface + `GeminiLlmClient` (`gemini-3.5-flash-lite`, `LLM_API_KEY` read strictly server-side, timeout/backoff/quota handling) + `docs/ai.md` (2026-11-27)
- [x] Sliding-window per-user rate limit on `/api/ai/**` (`AiRateLimitFilter`) + per-user response caching (`AiCacheService`) + strict schema/grounding retry & rule fallback (`AiStructuredExecutor`) (2026-11-27)
- [x] Daily Recommendation (`RuleRecommendationEngine` + `GET /api/ai/recommendation`), Dashboard AI Suggestion card (`AI`/`RULE` `SourceTag`, disclaimer, `"Add as task"` -> Approval Inbox), and global TopBar Approval Inbox + Agent modal (2026-11-27)
- [x] Job Description Analysis (`POST/GET /api/ai/jd-analysis`, `V10` persistence on `job_applications`, strict profile/project grounding, `"Analyse with AI"` tab in `JobDetailDrawer`, `"Turn checklist into tasks"` batch proposals) (2026-11-27)
- [x] Monthly Summary AI (`POST /api/ai/monthly-summary/{yyyy-MM}`, `MonthlySummaryGrounder` numeric verification, `V10` persistence on `monthly_reports`, interactive summary panel in `MonthlyPlannerPage`) (2026-11-27)
- [x] Bounded Agent Mode (`POST /api/ai/agent`, max 4 tool calls, `AgentToolRegistry` blocking `userId` arguments with `403`, `proposeTask` proposal-only) + unit/integration test suite mocking `LlmClient` (2026-11-27)
- [ ] **Phase 7 (AI Layer) Test Gate**: Run `mvn test` and `npm run build`, test recommendation/JD analysis/monthly summary/agent with & without `LLM_API_KEY`, verify Approval Inbox creates real tasks only after approval, and review interview explanation of `"how the AI workflow works"`

## Phase 9: Settings, Testing, Security Audit & Polish
- [x] `/app/settings` page (profile, time zone, connected accounts, notification preferences) (2026-11-27)
- [x] Security audit & hardening (`SecurityConfig` `nosniff`/`DENY`/`Referrer-Policy` headers, `@Valid` on DailyLog/Reminder requests, `GlobalExceptionHandler` full 4xx/5xx coverage with zero stack traces, Git secret scan, and `TwoUserIsolationTest` across all 7 modules) (2026-11-29)
- [x] Backend JaCoCo coverage (`jacoco-maven-plugin`) + expanded unit/controller tests (`ProgressCalculatorTest`, `DailyLogServiceTest`, `JwtServiceTest`, `GlobalExceptionHandlerTest`, `ProjectServiceTest`, `TwoUserIsolationTest`) + Frontend Vitest & React Testing Library tests (`SidebarPlannerDropdown`, `PracticeFormModal`, `ActivityChartAndRing`) (2026-11-29)
- [x] Performance & Cleanup (`V12__performance_indexes.sql`, batched queries fixing N+1 in `ProjectService` & `GoalService`, `React.lazy` code splitting in `App.jsx`, removed dead placeholder pages, Swagger `@Tag` + `cookieAuth` config, updated `docs/erd.md` & `docs/api.md`) (2026-11-29)
- [x] Accessibility, Error Handling & Responsive Polish (WCAG AA 4.5:1 `--color-text-muted` & `--color-completed` contrast tokens, skip-to-content link, `role="img"` / `aria-label` on rings & charts, global offline notice banner, and `<ErrorBanner>` with Retry across pages) (2026-11-29)
- [x] **Phase 9A Test Gate**: Verified `mvn test` (`91` backend tests across `29` suites, JaCoCo `78.6%` line coverage), `npm test` (`5` RTL tests across `3` suites), `npm run build` (`vite` code-split bundle), and headless Lighthouse (`100` Accessibility on `/login`) (2026-11-29)

## Phase 9B: Deployment, README, Demo Safety & Interview Prep
- [x] Verified current free/starter hosting pricing (`2026-11-29`: Vercel, Netlify, Render, Railway, Koyeb, TiDB Cloud Starter, Aiven) + documented Docker Compose local fallback (2026-11-29)
- [x] Added production config & containerization (`application-prod.yml`, `backend/Dockerfile`, `backend/.dockerignore`, `docker-compose.yml`, updated `.env.example`) (2026-11-29)
- [x] Implemented Public Demo Safety (`DemoDataSeeder` `DEMO` role & `0000000000` dummy phone, `DemoReadOnlyFilter` blocking mutating requests with `403 DEMO_READ_ONLY`, `AuthService` phone masking, `"Demo data"` banner in `AppShell.jsx`, `DemoReadOnlyFilterTest` + `DemoDashboardIntegrationTest` assertions; verified `94` backend + `5` frontend tests green and clean Vite build) (2026-11-29)
- [x] Added recruiter-friendly [`README.md`](README.md) (Mermaid architecture, 5-step setup, env table, security/AI guardrails, honest limitations, Git dates `2026-11-26`–`2026-11-29`) and [`docs/interview.md`](docs/interview.md) (pitch, deep dives, 3 challenges, 25 code-grounded Q&As) (2026-11-29)
- [x] Full-stack production & UX upgrade: replaced decorative `TopBar` search with live `Cmd/Ctrl+K` `CommandPalette` + user-scoped `/api/search` (`SearchController`/`SearchService`), activated interactive `Today's Focus` checkboxes on Dashboard, wired `rememberMe` JWT/cookie lifetime + one-click `demoEnabled` login when `demo` profile is active, replaced `"Coming soon"` tooltip with honest password-help drawer, enhanced `Modal` focus restoration & scroll lock + SVG favicon + dynamic document titles + `tabular-nums`, added `frontend/Dockerfile` + `nginx.conf` + `vercel.json` + `_redirects` + `render.yaml` + `.github/workflows/ci.yml`, cleared compiler/validator deprecation warnings (`GeminiLlmClient`, `GitHubClient`, `ReportDtos`, `ProfileDtos`), expanded `TwoUserIsolationTest` (`/api/search`) & added `RateLimitFilterTest` (`98` backend tests / `79.1%` line coverage, `6` frontend tests, executable Spring Boot JAR + Vite bundle clean) (2026-11-29)
- [ ] **Phase 9B Live Deploy & Release Gate**: Local MySQL/Docker/cloud CLIs are not installed on this machine and `git push` + cloud host accounts/secrets require user authorization; complete live DB boot, Render/TiDB/Vercel deploy, smoke test, and `git push`

## Phase 10 / Milestone 1: Engineering Reassessment, Roadmap & Stability Hygiene (2026-11-30)
- [x] Full codebase reassessment, local Windows toolchain discovery (`D:\Program Files\Java\jdk-24`, Maven `3.9.11`, Node `22.20.0`; `mysqld.exe` DLL-blocked `-1073741515`, Docker absent), weighted completion scorecard (`docs/audit.md`), and prioritized roadmap + master task tracker (`docs/roadmap.md`) (2026-11-30)
- [x] Decoupled DB `@Transactional` boundaries from external Gemini/GitHub HTTP calls in `AgentService`, `DailyRecommendationService`, `JdAnalysisService`, `MonthlySummaryService`, `ReportService.regenerateReport`, and `GitHubService` (2026-11-30)
- [x] Fixed `GitHubService.connect` `"GITHUB_RATE_LIMITED"` status mapping, fixed `SearchService` null-topic coding label, added `@Valid` to `ProjectController.toggleMilestoneComplete`, and extracted `SlidingWindowRateLimiter` with stale-bucket pruning for `AuthRateLimitFilter` & `AiRateLimitFilter` (2026-11-30)
- [x] Updated `README.md` with Windows PowerShell `npm.cmd` / `D:\` PATH guidance and links to `docs/audit.md` and `docs/roadmap.md` (2026-11-30)
- [x] Expanded frontend Vitest/RTL tests (`LoginPage.test.jsx`, `AiModals.test.jsx`) and re-verified `101/101` backend tests (`79.2%` JaCoCo lines), `10/10` frontend tests across `6` suites, and clean Vite build (2026-11-30)
