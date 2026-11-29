# PathPilot REST API Documentation

Base URL (local): `http://localhost:8080`

## Authentication Mechanism (Option A)

- **Stateless JWT in an `httpOnly` Cookie**: On `POST /api/auth/login`, the backend signs a short-lived HS256 JWT (default 30 minutes via `JWT_EXPIRATION_MINUTES`) and sets the `pathpilot_token` cookie (`HttpOnly`, `SameSite=Lax`, `Secure` controlled by `JWT_COOKIE_SECURE`).
- Frontend requests use `credentials: 'include'` so the browser attaches the cookie automatically without exposing the token to JavaScript (`localStorage` is never used).
- **Server-derived identity**: Protected endpoints read the user ID strictly from `CurrentUser.id()` (Spring `SecurityContext`), never from the request body or query params. Every future user-owned repository query must filter by `CurrentUser.id()` (for example `findAllByUserId(CurrentUser.id())`).
- **Swagger UI**: Available at `/swagger-ui.html` **only** when the `local` Spring profile is active.

---

## Standard Error Response

All error responses (`400`, `401`, `409`, `429`, `500`) return:

```json
{
  "timestamp": "2026-11-26T13:00:00Z",
  "status": 400,
  "code": "VALIDATION_ERROR",
  "message": "Input validation failed.",
  "fieldErrors": {
    "email": "Enter a valid email address."
  }
}
```

---

## Public Endpoints

### 1. Health Check
- **Method & Path:** `GET /api/health`
- **Auth:** Public
- **Response (`200 OK`):**
  ```json
  {
    "status": "UP",
    "appName": "PathPilot",
    "time": "2026-11-26T13:00:00Z",
    "demoEnabled": true
  }
  ```

### 2. Register User
- **Method & Path:** `POST /api/auth/register`
- **Auth:** Public
- **Rate Limit:** 5 attempts per 60 seconds per IP (`429 Too Many Requests` on 6th rapid request)
- **Request Body:**
  ```json
  {
    "fullName": "Alex Johnson",
    "phone": "9876543210",
    "email": "alex@example.com",
    "password": "Password123",
    "confirmPassword": "Password123"
  }
  ```
- **Validation & Behavior:**
  - `fullName`: required, 2–150 characters.
  - `phone`: required, digits only, 10–15 digits, unique.
  - `email`: required, valid email format, normalized lowercase, unique.
  - `password`: minimum 8 characters with at least 1 letter and 1 number; hashed with BCrypt before saving.
  - `confirmPassword`: must match `password`.
  - Automatically creates a `user_profiles` row with default `time_zone = "Asia/Kolkata"`.
- **Response (`201 Created`):**
  ```json
  {
    "id": 1,
    "fullName": "Alex Johnson",
    "email": "alex@example.com",
    "phone": "9876543210",
    "role": "USER",
    "timeZone": "Asia/Kolkata",
    "createdAtUtc": "2026-11-26T13:00:00Z"
  }
  ```

### 3. Login
- **Method & Path:** `POST /api/auth/login`
- **Auth:** Public
- **Rate Limit:** 5 attempts per 60 seconds per IP (`429 Too Many Requests` on 6th rapid request)
- **Request Body (`identifier` accepts email OR phone; optional `rememberMe` extends cookie & JWT lifetime to 7 days):**
  ```json
  {
    "identifier": "alex@example.com",
    "password": "Password123",
    "rememberMe": false
  }
  ```
- **Response (`200 OK`):**
  - Sets `Set-Cookie: pathpilot_token=<jwt>; Path=/; Max-Age=1800; HttpOnly; SameSite=Lax`
  - Body: `UserDto` (same JSON fields as registration response).
- **Error (`401 Unauthorized`):** Returns generic `"Invalid credentials"` for both unknown user and wrong password.

### 4. Logout
- **Method & Path:** `POST /api/auth/logout`
- **Auth:** Public (idempotent cookie clear)
- **Response (`200 OK`):** Clears `pathpilot_token` (`Max-Age=0`) and returns `{"message": "Logged out successfully."}`.

---

## Protected Endpoints (Require Valid `pathpilot_token` Cookie)

### 5. Current Authenticated User
- **Method & Path:** `GET /api/auth/me`
- **Auth:** Required (`401 Unauthorized` if missing/invalid/expired cookie)
- **Response (`200 OK`):** `UserDto` for `CurrentUser.id()`.

### 6. Dashboard Progress Summary
- **Method & Path:** `GET /api/progress/dashboard?date=YYYY-MM-DD` (`date` optional, defaults to today in the user's profile `timeZone`)
- **Auth:** Required (`401 Unauthorized` if missing/invalid cookie)
- **Behavior:** Reads all records filtered strictly by `CurrentUser.id()`, computes completion rates via `ProgressCalculator` (returning `null` when nothing is planned, excluding `RESCHEDULED` tasks from both sides), computes the honest coding streak, builds 12 Mon–Sun `githubWeeks`, and generates a deterministic `RULE`-sourced recommendation.

---

## Daily Planner Endpoints (All Require Auth & Filter by `CurrentUser.id()`)

- `GET /api/tasks?date=YYYY-MM-DD` — Lists active (non-soft-deleted) tasks for the given date ordered by priority, start time, id.
- `GET /api/tasks/unfinished-before?date=YYYY-MM-DD` — Lists `PLANNED` / `PENDING` tasks from earlier dates for Step 1 Chooser / carry-forward.
- `GET /api/tasks/month-summary?month=YYYY-MM` — Returns per-day Completed/Pending/Skipped counts and `day_status` for the month calendar strip.
- `POST /api/tasks` — Creates a task (validates title, `endTime > startTime`, 10 allowed `TaskCategory` values, `TaskPriority`, `TaskStatus`).
- `PUT /api/tasks/{id}` — Updates a task and appends old/new values to `record_history`.
- `PATCH /api/tasks/{id}/status` — Updates status (`PLANNED`, `COMPLETED`, `PENDING`, `SKIPPED`, `RESCHEDULED`); `RESCHEDULED` creates a linked copy on `rescheduleToDate` and keeps the original record.
- `PATCH /api/tasks/{id}/reminder` — Saves reminder flag and time on the task.
- `DELETE /api/tasks/{id}` — Soft-deletes a task (`deleted_at_utc`) and records `DELETED` in `record_history`.
- `POST /api/tasks/carry-forward` — Copies chosen `PLANNED`/`PENDING` tasks to `targetDate` (`carried_from_task_id`) and marks originals `RESCHEDULED`.
- `GET /api/tasks/{id}/history` — Returns `record_history` audit entries for the user's task (`404` if not owned by caller).
- `GET /api/daily-logs/{date}` & `PUT /api/daily-logs/{date}` — Reads/saves `"What I learned today"` reflection note + `learning_records`.
- `POST /api/daily-logs/{date}/rest-day` — Confirms a rest day (`day_status = REST_DAY`).
- `GET /api/learning-records?date=YYYY-MM-DD` & `POST /api/learning-records` — Lists/creates learning topic entries with minutes spent.

---

## Weekly & Monthly Planner Endpoints (All Require Auth & Filter by `CurrentUser.id()`)

- `GET /api/goals?scope=WEEK|MONTH&start=YYYY-MM-DD` — Lists goals for that Monday-to-Sunday week or calendar month. `done_count` is `CALCULATED` from linked tasks or period logs (`coding_activities`, `job_applications`, `project_milestones`) when available, otherwise `MANUAL`.
- `POST /api/goals`, `PUT /api/goals/{id}`, `DELETE /api/goals/{id}` (soft delete), `POST /api/goals/carry-forward` (creates copy in new period and marks original `RESCHEDULED`).
- `GET /api/planner/weekly-review?start=YYYY-MM-DD` & `POST /api/planner/weekly-review` — Reads/saves per-week review notes (`whatWentWell`, `carryForwardNotes`).
- `GET /api/progress/weekly?start=YYYY-MM-DD` — Weekly completion metrics, category rates, per-day counts (Mon–Sun), and tasks.
- `GET /api/progress/monthly?month=YYYY-MM` — Monthly completion metrics (same `ProgressCalculator` math as Dashboard), category rates, change vs previous month (`null` if previous month has no data), day summaries, and dated milestones.

---

## Reminders & Notification Preferences (In-App Option A)

- `GET /api/notifications/preferences` & `PUT /api/notifications/preferences` — Reads/updates `browserEnabled`, `leadMinutes` (`0..120`, e.g. `0, 5, 10, 30`), `quietHoursStart`, and `quietHoursEnd`. Updating `leadMinutes` recalculates `reminder_at_utc` for active reminder-enabled tasks.
- `GET /api/reminders/upcoming?hours=24` — Returns active reminder-enabled tasks due from the start of the user's local today through the next `hours` hours, including `inQuietHours`.

---

## Coding Activity, Profile Links & GitHub Sync (All Require Auth & Filter by `CurrentUser.id()`)

- `GET /api/coding?from=&to=&platform=&topic=&result=&page=0&size=10` — Lists non-soft-deleted manual coding practice entries in the date range with platform/topic/result filtering and pagination.
- `POST /api/coding` — Logs a manual coding practice entry (`MANUAL` source, Bean Validation) and writes a `CREATE` audit row to `record_history`.
- `PUT /api/coding/{id}` — Updates a manual coding practice entry owned by `CurrentUser.id()` and writes an `UPDATE` audit row to `record_history`.
- `DELETE /api/coding/{id}` — Soft-deletes a manual coding practice entry (`deleted_at_utc`) and preserves audit history in `record_history`.
- `GET /api/coding/{id}/history` — Returns `record_history` entries for that coding activity.
- `GET /api/coding/heatmap?from=&to=&source=github|manual|combined` — Returns per-day counts separated by source (`githubCount`, `githubCommitCount`, `manualCount`, `manualSolvedCount`, `combinedCategory`) so imported and manual activity are never silently blended.
- `GET /api/coding/day/{date}` — Returns imported `github_events`, manual `coding_activities`, `learning_records`, and `project_worklogs` for the `"Activity on <date>"` drawer.
- `GET /api/coding/streak?from=&to=` — Computes attempted/solved totals, honest current & longest streak (`ProgressCalculator`), practice days %, neutral `"no record"` inactive periods, Recharts chart series, and a deterministic `RULE` encouragement banner.
- `GET /api/profile` & `PUT /api/profile` — Reads/updates full Settings > Profile (`timeZone`, `targetRoles`, `skills` with level `Beginner`/`Working`/`Comfortable`, plus `portfolioUrl`, `githubInput` [username or `https://github.com/...` URL], `leetcodeUrl`, `codingbatUrl`, `linkedinUrl` validated as `https://` URLs).
- `GET /api/profile/links` & `PUT /api/profile/links` — Reads/updates `githubUsername`, `githubUrl`, `leetcodeUrl`, `codingbatUrl`, `portfolioUrl`, and `linkedinUrl` on `user_profiles` (`https://` validated; LeetCode/CodingBat are bookmark links only; never scraped).
- `POST /api/github/connect` — Verifies a GitHub username via `GET https://api.github.com/users/{username}`, optionally encrypts a personal access token (AES-GCM, never returned to the browser), saves `connected_accounts` + `user_profiles.github_username`, and runs an initial sync.
- `GET /api/github/status` — Returns connection status, username, `hasToken` boolean (never the token), `lastSyncedAtUtc`, `lastSyncStatus`, `lastSyncError`, and `storedEventsCount`.
- `POST /api/github/sync` — Fetches up to 300 public events from the last 30 days via GitHub REST API (`ETag` / `If-None-Match` conditional request support) and de-duplicates by `(user_id, external_event_id)`. Also runs twice daily (`02:00` and `14:00`) via `@Scheduled`. Returns `429` with a friendly reset message if rate-limited.
- `GET /api/github/repos` — Returns up to 10 recently pushed public repositories (`name`, `fullName`, `language`, `pushedAtUtc`, `htmlUrl`, `stars`) from GitHub REST API.
- `GET /api/github/events?from=&to=` — Lists stored `github_events` (`IMPORTED` / `DEMO`) for the user in the requested date range.

---

## Projects, Milestones, Work Logs & Media (All Require Auth & Filter by `CurrentUser.id()`)

- `GET /api/projects` — Lists non-soft-deleted projects owned by `CurrentUser.id()` with `completedMilestones`, `totalMilestones`, and `progress` (`ProgressCalculator.calculateProjectProgress`, returning `null` when 0 milestones).
- `GET /api/projects/{projectId}` — Returns `ProjectDetailDto` (project summary, milestones, work logs newest-first, media items, and `record_history` status/audit history). Returns `404 PROJECT_NOT_FOUND` if missing or owned by another user.
- `POST /api/projects` — Creates a project (validates `title` required, `liveUrl` and `repoUrl` as `http://`/`https://`, `status` in `PLANNED`, `CURRENT`, `COMPLETED`, `PAUSED`) and writes `CREATE` to `record_history`.
- `PUT /api/projects/{projectId}` — Updates project fields and records `STATUS_CHANGE` or `UPDATE` in `record_history`.
- `PATCH /api/projects/{projectId}/status` — Updates project status (`Planned`, `Current`, `Completed`, `Paused`) with optional note and records `STATUS_CHANGE` in `record_history`.
- `DELETE /api/projects/{projectId}` — Soft-deletes the project (`deleted_at_utc`) and records `DELETE` in `record_history`.
- `POST /api/projects/{projectId}/milestones`, `PUT /api/projects/{projectId}/milestones/{milestoneId}`, `DELETE /api/projects/{projectId}/milestones/{milestoneId}` — Creates, updates (including editable `completedDate`), and soft-deletes milestones.
- `PATCH /api/projects/{projectId}/milestones/{milestoneId}/complete` — Toggles milestone completion (`{"completed": true, "completedDate": "YYYY-MM-DD"}`); defaults `completedDate` to today in the user's `timeZone` when completing.
- `POST /api/projects/{projectId}/worklogs`, `PUT /api/projects/{projectId}/worklogs/{worklogId}`, `DELETE /api/projects/{projectId}/worklogs/{worklogId}` — Creates, updates, and soft-deletes dated project work logs (returned newest-first; also surfaced in `GET /api/coding/day/{date}` and `GET /api/progress/monthly`).
- `POST /api/projects/{projectId}/media/upload` (`multipart/form-data`: `file`, optional `caption`) — Uploads a screenshot (`PNG`, `JPG`, or `WebP`, max `2 MB`, max `6` per project). Validates extension, MIME type, size, and image magic bytes on the server, generates a random UUID filename, and stores outside the web root (`app.uploads.dir`).
- `POST /api/projects/{projectId}/media/video` — Saves a validated `http://`/`https://` demo video link with optional caption.
- `GET /api/projects/{projectId}/media/{mediaId}/file` — Serves the stored screenshot only to its authenticated owner with `X-Content-Type-Options: nosniff`.
- `DELETE /api/projects/{projectId}/media/{mediaId}` — Deletes a screenshot (from DB and disk) or demo video link.

---

## Job Applications, Status History & Follow-ups (All Require Auth & Filter by `CurrentUser.id()`)

Manual entry only (no scraping or external site fetches).

- `GET /api/jobs?search=&status=&from=&to=&page=0&size=10` — Lists non-soft-deleted applications owned by `CurrentUser.id()` with search, status, applied-date range filtering, and pagination (`size=500` for View All).
- `GET /api/jobs/stats` — Computes `total`, per-status counts (`INTERESTED`, `TO_APPLY`, `APPLIED`, `FOLLOW_UP_NEEDED`, `ASSESSMENT`, `INTERVIEW`, `REJECTED`, `OFFER_RECEIVED`), and `followupsDueThisWeek` (pending follow-ups with `dueDate <= today + 7d`).
- `GET /api/jobs/followups/upcoming` — Lists pending follow-ups due within the next 7 days plus overdue items (`overdue: true`), sorted by `dueDate ASC`.
- `PATCH /api/jobs/followups/{followupId}/done` — Marks a follow-up `DONE` and updates the application's active `followupDate`.
- `PATCH /api/jobs/followups/{followupId}/reschedule` — Reschedules a follow-up date (`dueDate >= appliedDate`) and recalculates `reminder_at_utc`.
- `GET /api/jobs/{id}` — Returns `JobApplicationDetailDto` including sanitized plain-text `jobDescription`, `prepChecklist`, `statusHistory` (newest-first with `changedAtUtc`), and `followups` (`404 JOB_NOT_FOUND` if not owned by caller).
- `POST /api/jobs` — Creates an application (validates `companyName`, `roleTitle`, `appliedDate` not > 7 days in future, `followupDate >= appliedDate`, `interviewDate >= appliedDate`, `jobUrl` as `http://`/`https://`, strips HTML/script tags from pasted job descriptions), writes the initial `job_status_history` row, and creates a `job_followups` reminder if `followupDate` is set.
- `PUT /api/jobs/{id}` — Updates application details, appends to `job_status_history` if status changed, and syncs the pending follow-up reminder.
- `PATCH /api/jobs/{id}/status` — Updates status from table dropdown or drawer and writes `(previousStatus, newStatus, changedAtUtc, note)` to `job_status_history`.
- `PUT /api/jobs/{id}/checklist` — Replaces the editable interview prep checklist (`[{id, text, done}]`).
- `DELETE /api/jobs/{id}` — Soft-deletes the application and its pending follow-ups.
- `GET /api/reminders/upcoming?hours=24` — Now also includes pending `FOLLOWUP` reminders due today or tomorrow (linking to `/app/projects?tab=applications&jobId=...`).

---

## AI Assistant & Proposal Inbox (`/api/ai/*` — All Require Auth & Rate-Limited per User)

See [docs/ai.md](docs/ai.md) for the swappable `LlmClient` design, privacy rules, grounding validation, and tool-calling loop diagram.

- `GET /api/ai/recommendation?date=&refresh=false` — Evaluates deterministic daily facts (`RuleRecommendationEngine`), optionally asks `LlmClient` (`gemini-3.5-flash-lite` via server-side `LLM_API_KEY`) for natural wording & task draft, caches per user/day, and falls back cleanly to `RULE` when unconfigured, rate-limited, or invalid JSON. Returns `source` (`"AI"` | `"RULE"`), `disclaimer`, optional `notice`, `facts`, and `proposedTask`.
- `POST /api/ai/jd-analysis` — Accepts `{ jobApplicationId?, jobDescription? }`, strips HTML (`MAX_JD_CHARS = 8000`), compares strictly against Settings skills (respecting `Beginner`/`Working`/`Comfortable`) and the user's saved projects, falls back to `RuleJdAnalyzer` if needed, and persists JSON on `job_applications` (`V10`).
- `GET /api/ai/jd-analysis/{jobApplicationId}` — Returns the persisted `JdAnalysisResponse` for an owned application (`404 JOB_NOT_FOUND` for other users).
- `POST /api/ai/monthly-summary/{yyyy-MM}?refresh=false` — Summarizes saved monthly snapshot numbers, topics, milestones, and goals; `MonthlySummaryGrounder` rejects any LLM output citing numbers absent from the snapshot; caches per user/month and persists JSON on `monthly_reports`.
- `GET /api/ai/proposals?status=PENDING` — Lists AI proposals (`ai_proposals`) owned by `CurrentUser.id()`.
- `POST /api/ai/proposals/task` & `POST /api/ai/proposals/tasks/batch` — Creates `PENDING` task proposals (`ai_proposals`) without modifying real tasks or logs.
- `POST /api/ai/proposals/{id}/approve` — Approves an owned `PENDING` proposal: creates the real `Task` (`data_source = "AI"`), updates/creates `daily_logs`, and writes `record_history` (`CREATE` / `"Approved AI task proposal"`).
- `POST /api/ai/proposals/{id}/reject` — Marks an owned `PENDING` proposal `REJECTED`.
- `POST /api/ai/agent` — Runs the bounded tool-calling loop (`MAX_TOOL_CALLS = 4`) across `getRecordedActivity`, `calculateProgress`, `findOverdueTasks`, `analyzeJobDescription`, and `proposeTask` (proposal-only). Forbids passing `userId`/`user_id` in tool args (`403 FORBIDDEN_TOOL_ARGUMENT`).

---

## Monthly Reports & Insights (All Require Auth & Filter by `CurrentUser.id()`)

Every report is reproducible from raw records (`ProgressCalculator` + repositories) and cached in `monthly_reports` (`V11` adds `snapshot_json`, `source_hash`, `last_recomputed_at_utc`, `snapshot_closed`) plus per-technology `learning_targets_json` on `user_profiles`.

- `GET /api/reports/{yyyy-MM}` — Loads the cached monthly snapshot if `source_hash` matches raw records (never mutating closed month data or `lastRecomputedAtUtc`), or recomputes from raw records when missing or when any underlying daily record was added/edited/deleted (setting `updatedJustNow: true` when recomputed over an existing snapshot). Includes:
  - Row 1 stat cards (`learningHours`, `codingAttemptedTotal`/`codingSolvedCount` split, `milestonesCompletedInMonth`, `jobApplicationsSubmitted`) with previous-month change chips (`null` when the previous month has no data).
  - Row 2: Learning Progress per technology (`percent` computed **only** when `targetHours` is set), Coding Practice manual donut (`LeetCode`, `CodingBat`, `Others`), Projects Progress (`ProgressCalculator.calculateProjectProgress`, `null` when 0 milestones), and Technologies Learned chips (`learning_records` + `COMPLETED` tasks only).
  - Row 3 & Extra sections: AI Summary (with calculated fallback bullet points if AI is unavailable), Monthly Goals + honest `goalsNotCompleted`, Learning Days + mini calendar, Tasks Planned vs Completed (`ProgressCalculator`), GitHub commits per week (`IMPORTED`), Follow-ups & Interviews (`MANUAL`), Suggested Next-Month Priorities (`RULE` + optional `AI`), and Formulas Footnote.
- `POST /api/reports/{yyyy-MM}/regenerate` — Rate-limited per user (`AiRateLimitFilter`). Re-runs `MonthlySummaryService` (`refresh=true`) with `MonthlySummaryGrounder` + `RULE` fallback and refreshes the stored report snapshot.
- `GET /api/reports/{yyyy-MM}/export` — Returns a downloadable JSON snapshot (`Content-Disposition: attachment; filename="pathpilot-monthly-report-{yyyy-MM}.json"`) containing `exportedBy`, `exportedAtUtc`, `sourceLegend`, and the full reproducible `report`.
- `PUT /api/reports/learning-targets` — Saves per-technology monthly target hours (`[{ topic, targetHours }]`) on `user_profiles.learning_targets_json` so Learning Progress bars only show `%` when a target is defined.
- **Month-End Scheduler (`MonthEndReportScheduler`)** — `@Scheduled(cron = "0 5 * * * *")` runs hourly and closes the finished month's snapshot (`snapshot_closed = true`) when it is the 1st day of the new month in each user's configured `timeZone`.

---

## Global Workspace Search (Requires Auth)

- `GET /api/search?q=...` — Searches tasks, projects, job applications, and coding practice entries owned strictly by `CurrentUser.id()` (top 4 matches per category, query trimmed and capped at 80 characters).

---

## Security Headers, Consistent Error Shape & Swagger UI

- **Security Headers (`SecurityConfig`)**: Every HTTP response enforces `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, and `Referrer-Policy: strict-origin-when-cross-origin`.
- **Consistent Error Shape (`GlobalExceptionHandler`)**: All 4xx/5xx responses return `{ timestamp, status, code, message, fieldErrors }` with zero Java stack traces or internal exception class names exposed.
- **Swagger / OpenAPI (`OpenApiConfig`)**: Under the `local` Spring profile, `/swagger-ui.html` groups all 15 controllers with `@Tag` descriptions and documents the `cookieAuth` (`pathpilot_token` httpOnly cookie) scheme.
- **Performance (`V12__performance_indexes.sql`)**: Composite indexes on `tasks`, `project_milestones`, `project_worklogs`, `ai_proposals`, and `record_history`, plus batched loading in `ProjectService.listProjects` and `GoalService.listGoals` to prevent N+1 queries.






