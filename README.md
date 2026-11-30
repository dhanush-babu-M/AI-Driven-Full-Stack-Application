# 1. PathPilot

![Java](https://img.shields.io/badge/Java-17%2B-007396?style=flat-square)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-6DB33F?style=flat-square)
![React](https://img.shields.io/badge/React-18.3.1-61DAFB?style=flat-square)
![Vite](https://img.shields.io/badge/Vite-7.3.8-646CFF?style=flat-square)
![Tailwind CSS](https://img.shields.io/badge/Tailwind%20CSS-3.4.17-06B6D4?style=flat-square)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=flat-square)

---

## Table of Contents

- [2. Short Project Introduction](#2-short-project-introduction)
- [3. What Is PathPilot?](#3-what-is-pathpilot)
- [4. Why Was PathPilot Built?](#4-why-was-pathpilot-built)
- [5. Main Features and Capabilities](#5-main-features-and-capabilities)
- [6. Application Screenshots](#6-application-screenshots)
- [7. Technology Stack](#7-technology-stack)
- [8. System Architecture](#8-system-architecture)
- [9. Project Folder Structure](#9-project-folder-structure)
- [10. Prerequisites and Software Requirements](#10-prerequisites-and-software-requirements)
- [11. Installation Guide for Windows](#11-installation-guide-for-windows)
- [12. Environment Variables Setup](#12-environment-variables-setup)
- [13. Database Setup (MySQL 8)](#13-database-setup-mysql-8)
- [14. Backend Setup (Java and Spring Boot)](#14-backend-setup-java-and-spring-boot)
- [15. Frontend Setup (React and Vite)](#15-frontend-setup-react-and-vite)
- [16. Running the Complete Application](#16-running-the-complete-application)
- [17. Demo Account Instructions](#17-demo-account-instructions)
- [18. API Documentation](#18-api-documentation)
- [19. Testing Instructions](#19-testing-instructions)
- [20. Docker Setup](#20-docker-setup)
- [21. AI Integration Setup (Gemini)](#21-ai-integration-setup-gemini)
- [22. GitHub Integration Setup](#22-github-integration-setup)
- [23. Troubleshooting Common Errors](#23-troubleshooting-common-errors)
- [24. Security and Privacy](#24-security-and-privacy)
- [25. Current Development Status](#25-current-development-status)
- [26. Future Improvements](#26-future-improvements)
- [27. Deployment Guide](#27-deployment-guide)
- [28. Contribution Guidelines](#28-contribution-guidelines)
- [29. License](#29-license)

---

## 2. Short Project Introduction

**PathPilot** (*"Track . Learn . Grow"*) is a full-stack career-execution web application built with **Java 17**, **Spring Boot 4.2.0**, **MySQL 8**, and **React 18**. It helps students, fresh graduates, and software developers organize daily study tasks, coding practice, GitHub activity, portfolio projects, and job applications inside one secure, data-honest workspace.

---

## 3. What Is PathPilot?

PathPilot is a single-accountability workspace where every career-prep signal connects:

- Your daily **tasks and study hours** feed into weekly, monthly, and dashboard completion rings.
- Your **coding logs and GitHub commits** combine into a unified coding streak and heatmap.
- Your **portfolio milestones and job applications** live side by side with interview prep checklists and AI job-description gap checks.
- Your **AI assistant** reads only your own records and puts task suggestions into an **Approval Inbox** so nothing changes in your planner unless you click **Approve**.

Every percentage and streak shown in the UI comes from saved database records using documented formulas inside [ProgressCalculator.java](backend/src/main/java/com/pathpilot/progress/ProgressCalculator.java).

---

## 4. Why Was PathPilot Built?

Preparing for software engineering roles usually breaks across five disconnected tools: a to-do app, a spreadsheet for LeetCode problems, GitHub's profile graph, text notes for projects, and another sheet for job applications.

PathPilot solves three practical problems:

1. **Fragmented Tracking**: Keeps daily study, coding practice, projects, and job follow-ups in one database (`21` MySQL tables).
2. **Dishonest Metrics**: Many trackers hide rescheduled tasks or fabricate streaks. PathPilot labels every number by source (`MANUAL`, `IMPORTED`, `CALCULATED`, `AI`, or `DEMO`) and distinguishes unrecorded days from confirmed rest days.
3. **Unsafe AI Tools**: Instead of letting an LLM silently modify your schedule or hallucinate stats, PathPilot verifies AI summary numbers against saved snapshots and requires explicit human approval for AI-created tasks.

---

## 5. Main Features and Capabilities

| Area | Route(s) | Implemented Capabilities |
| --- | --- | --- |
| **Authentication & Intro** | `/login`, `/welcome` | Email/phone + BCrypt login, registration with password strength meter, `Remember me` (`7`-day JWT cookie vs default `30`-minute cookie), one-time welcome transition, conditional demo login button |
| **Global Search** | Top Bar (`Ctrl+K` / `Cmd+K`) | Command Palette (`CommandPalette.jsx`) searching pages, quick actions, and live user records (`/api/search`) across tasks, projects, jobs, and coding logs |
| **Dashboard** | `/app/dashboard` | Timezone-aware greeting, daily completion ring, 4 category completion rates, interactive **Today's Focus** task checkboxes, coding streak, GitHub heatmap preview, active project bar, recent jobs, upcoming follow-ups, and AI Daily Suggestion card |
| **Planners** | `/app/planner/daily`, `/weekly`, `/monthly` | Daily tasks with priorities/status cycling/rescheduling, unfinished-task carry-forward modal, daily learning logs with edit audit history (`record_history`), confirmed rest days, weekly goals & reflection reviews, monthly completion calendar & goal progress |
| **Coding & GitHub** | `/app/coding` | Manual coding practice log (platform, topic, difficulty, solved count, duration, notes), search/filter/pagination, combined manual + GitHub heatmap with click-to-inspect day drawer, GitHub sync with encrypted PAT (`ConnectedAccount`), and profile quick links (`LeetCode`, `CodingBat` as saved outbound links) |
| **Projects & Jobs** | `/app/projects`, `/app/projects/:id` | Portfolio project cards, weighted milestone completion bars, chronological worklogs, validated local screenshot uploads (`.png`/`.jpg`/`.webp`, max `2 MB`), job pipeline (`SAVED` -> `APPLIED` -> `OA` -> `INTERVIEW` -> `OFFER`/`REJECTED`), follow-up reminders, status timeline, interview checklist, and **AI Job Description Analysis** |
| **Monthly Reports** | `/app/reports/:yyyy-MM` | Reproducible server-cached monthly snapshots (`monthly_reports`), `SHA-256` source hash recomputation, month-over-month deltas, customizable per-technology target hours, AI executive narrative with deterministic rule fallback, JSON export, and A4 Print / Save as PDF layout |
| **AI Assistant & Inbox** | Top Bar **Ask AI** / **Inbox** | Bounded agent (`AgentService`, max `4` tool steps) + Approval Inbox (`Pending` / `Approve` / `Reject`) powered by Google Gemini (`LLM_API_KEY`) or deterministic rule engines (`RuleRecommendationEngine`, `RuleJdAnalyzer`) |
| **Reminders & Settings** | `/app/settings` | Timezone selection, target roles, skill proficiency tags (`Beginner` / `Working` / `Comfortable`), external profile URLs, and browser tab task/follow-up notification settings (`NotificationPreferences`, `useReminders`) |

---

## 6. Application Screenshots

No screenshot image files are committed to the repository yet (`docs/screenshots/` has not been created). Once you start the app locally or deploy it, these screens are ready to capture:

- **Login & Registration** (`/login`)
- **Main Dashboard** (`/app/dashboard`) with completion ring and Command Palette (`Ctrl+K`)
- **Daily / Weekly / Monthly Planners** (`/app/planner/daily`)
- **Coding Activity & Heatmap** (`/app/coding`)
- **Projects & Job Detail Drawer** (`/app/projects`)
- **Monthly Report & A4 Print View** (`/app/reports/2026-11`)

---

## 7. Technology Stack

All versions below are verified directly against [backend/pom.xml](backend/pom.xml), [frontend/package.json](frontend/package.json), and build outputs:

| Layer | Technologies & Exact Versions |
| --- | --- |
| **Frontend Core** | React `^18.3.1`, React DOM `^18.3.1`, React Router DOM `^7.1.1`, Vite `7.3.8` (`@vitejs/plugin-react ^4.3.4`) |
| **Styling & Charts** | Tailwind CSS `^3.4.17`, CSS Design Tokens (`frontend/src/theme/tokens.css`), Recharts `^2.15.0`, `date-fns ^4.1.0` |
| **Backend Framework** | Java `17`+, Spring Boot `4.2.0` (`webmvc`, `security`, `data-jpa`, `validation`, `actuator`, `flyway`) |
| **Database & Migrations** | MySQL `8.0` (`mysql-connector-j`), Flyway (`flyway-mysql`, migrations `V1`–`V12`, `21` tables) |
| **API Docs & Security** | SpringDoc OpenAPI `3.2.1` (`local` profile only), BCrypt, HS256 JWT in `HttpOnly` cookies, AES-256-GCM PAT encryption |
| **AI & External APIs** | Google Gemini REST API (`gemini-3.5-flash-lite` default, optional) + deterministic rule fallbacks, GitHub REST API `2022-11-28` |
| **Testing & Packaging** | Backend: JUnit 5, Mockito, Spring Security Test, JaCoCo `0.8.13`; Frontend: Vitest `^5.1.2`, React Testing Library `^16.3.3`, `jsdom ^29.1.1` |

---

## 8. System Architecture

```mermaid
flowchart LR
  B["Browser (React 18 + Vite)<br/>HTTP JSON + HttpOnly JWT Cookie"] --> SEC

  subgraph SEC["Spring Security Filter Chain (Java 17 / Spring Boot 4.2)"]
    RL1["AuthRateLimitFilter<br/>(IP limit on /api/auth/*)"] --> JWT["JwtAuthenticationFilter<br/>(Validates JWT cookie)"]
    JWT --> DEMO["DemoReadOnlyFilter<br/>(Blocks writes for DEMO role)"]
    DEMO --> RL2["AiRateLimitFilter<br/>(Per-user limit on /api/ai/*)"]
  end

  RL2 --> CTRL["15 REST Controllers (@CurrentUser.id())"]
  CTRL --> SVC["Services & ProgressCalculator"]
  SVC --> DB[("MySQL 8.0<br/>Flyway V1-V12 (21 tables)")]
  SVC --> GH["GitHubClient (REST v2022-11-28)"]
  SVC --> AI["GeminiLlmClient / Rule Fallbacks"]
  AI --> PROP["AiProposal Queue -> User Approval -> Tasks"]
```

How requests flow:
1. React ([frontend/src/api/client.js](frontend/src/api/client.js)) sends requests to `VITE_API_URL` (`http://localhost:8080` locally) with `credentials: 'include'`.
2. Spring Security validates the `HttpOnly` JWT cookie and binds `CurrentUser.id()` from the verified token (never from the browser payload).
3. Controllers delegate to services, which validate input, query MySQL filtered by `userId`, and return consistent JSON (or `ApiErrorResponse` on errors).

---

## 9. Project Folder Structure

```text
pathpilot/
├── .env.example                      # Template for backend environment variables
├── .github/workflows/ci.yml          # GitHub Actions CI (backend tests + frontend build/tests)
├── docker-compose.yml                # Runs MySQL 8.0 + Spring Boot backend together in containers
├── render.yaml                       # Render Docker Web Service deployment blueprint
├── PROJECT_CONTEXT.md                # Architectural rules, design system & honesty contract
├── PROGRESS.md                       # Feature checklist and current verification status
├── README.md                         # This documentation
├── LICENSE                           # MIT License
├── docs/
│   ├── ai.md                         # AI design, guardrails & fallback specification
│   ├── api.md                        # REST endpoint contracts
│   ├── erd.md                        # Entity Relationship Diagram across all 21 MySQL tables
│   └── interview.md                  # Technical talking points & code-grounded Q&As
├── backend/
│   ├── Dockerfile                    # Multi-stage Maven + Temurin 17 JRE production image
│   ├── pom.xml                       # Maven dependencies & JaCoCo configuration
│   └── src/
│       ├── main/java/com/pathpilot/
│       │   ├── ai/                   # AgentService, JdAnalysisService, GeminiLlmClient, Rule engines
│       │   ├── auth/                 # AuthController, AuthService, DTOs
│       │   ├── coding/               # Coding practice CRUD, heatmap & streak aggregation
│       │   ├── common/               # SearchController/Service, GlobalExceptionHandler, HealthController
│       │   ├── config/               # AppProperties, SecurityConfig, OpenApiConfig
│       │   ├── github/               # GitHubClient, GitHubService, GitHubSyncScheduler
│       │   ├── job/                  # Job applications, followups & status history
│       │   ├── planner/              # Tasks, DailyLogs, Goals, WeeklyReviews, Reminders
│       │   ├── progress/             # DashboardService, ProgressCalculator, DemoDataSeeder
│       │   ├── project/              # Projects, milestones, worklogs & ProjectMediaStorageService
│       │   ├── report/               # MonthlyReport snapshots & MonthEndReportScheduler
│       │   ├── security/             # JwtService, Filters (JWT, Rate Limit, Demo Read-Only), AES-GCM
│       │   └── user/                 # ProfileController/Service, User & UserProfile entities
│       ├── main/resources/
│       │   ├── application.yml       # Core Spring settings
│       │   ├── application-local.yml # Local development DB & Swagger defaults
│       │   ├── application-prod.yml  # Strict production env settings
│       │   └── db/migration/         # Flyway SQL scripts V1__init.sql .. V12__performance_indexes.sql
│       └── test/java/com/pathpilot/  # 32 JUnit 5 / MockMvc test classes
└── frontend/
    ├── .env.example                  # Template for VITE_API_URL
    ├── Dockerfile                    # Multi-stage Vite build + Nginx static server
    ├── nginx.conf                    # SPA fallback routing & asset caching for Docker/Nginx
    ├── vercel.json                   # SPA rewrite rule for Vercel
    ├── public/_redirects             # SPA rewrite rule for Netlify
    ├── index.html                    # HTML entry point & SVG favicon
    ├── package.json                  # npm scripts & React dependencies
    ├── tailwind.config.js            # Tailwind theme wired to CSS variables
    ├── vite.config.js                # Vite & Vitest configuration
    └── src/
        ├── api/client.js             # Fetch wrapper + all backend API functions
        ├── components/               # Reusable UI, CommandPalette, charts, modals, AI dialogs
        ├── config/app.js             # App name & tagline constants
        ├── context/AuthContext.jsx   # Authenticated user state provider
        ├── hooks/                    # useAiInbox, useReminders
        ├── layouts/AppShell.jsx      # Sidebar + TopBar + Demo/Offline banners + Outlet
        ├── pages/                    # Login, Welcome, Dashboard, Planners, Coding, Projects, Report, Settings
        ├── test/                     # Vitest + React Testing Library test files
        ├── theme/tokens.css          # Central CSS color/spacing/radius tokens
        └── utils/                    # Auth & URL validation helpers
```

---

## 10. Prerequisites and Software Requirements

Before setting up PathPilot locally on Windows, understand what each tool does:

| Software | What It Does | Why PathPilot Needs It | Version Needed |
| --- | --- | --- | --- |
| **Git** | Version control tool | Downloads (`clones`) the project code onto your computer | Any recent version |
| **Java JDK** | Java compiler and runtime | Compiles and runs the Spring Boot backend | **JDK 17 or newer** (e.g. JDK 17, 21, or 24) |
| **Apache Maven** | Java build and dependency manager | Downloads backend libraries, runs tests, and starts Spring Boot | **Maven 3.9+** |
| **Node.js & npm** | JavaScript runtime & package manager | Installs React/Vite packages and runs the frontend server (`npm` comes bundled with Node.js) | **Node.js 20+ or 22 LTS** |
| **MySQL Server 8** *(or Docker)* | Relational database engine | Stores users, tasks, coding logs, projects, jobs, and monthly reports | **MySQL 8.0+** |
| **Docker Desktop** *(Optional)* | Container runner | Lets you launch MySQL 8 + Backend with one command instead of installing MySQL separately | Optional |

---

## 11. Installation Guide for Windows

### Step 1: Open PowerShell or Command Prompt
1. Press the **Windows Key** on your keyboard, type `PowerShell`, and press **Enter** (you can also use the terminal inside VS Code via **Terminal -> New Terminal**).
2. Check which tools are already installed by running:

```powershell
git --version
java -version
mvn -version
node -v
npm -v
```

**Expected successful output:** Each command prints a version number (for example `java version "17..."` or `"24..."`, `Apache Maven 3.9.x`, `v22.x.x`).

> **Windows Troubleshooting Notes:**
> - If a tool is already installed on another drive (for example `D:\Program Files\Java\jdk-24`, `D:\Program Files\apache-maven-3.9.11`, or `D:\Program Files\nodejs`) but says *"is not recognized"*, add its `bin` folder (and `JAVA_HOME`) to your Windows User/System **Environment Variables -> Path**, or set them for your current PowerShell session:
>   ```powershell
>   $env:JAVA_HOME = 'D:\Program Files\Java\jdk-24'
>   $env:PATH = "D:\Program Files\Java\jdk-24\bin;D:\Program Files\apache-maven-3.9.11\bin;D:\Program Files\nodejs;$env:PATH"
>   ```
> - If PowerShell blocks `npm` with `npm.ps1 cannot be loaded because running scripts is disabled on this system`, run `npm.cmd` (for example `npm.cmd install`, `npm.cmd run dev`, `npm.cmd test`, `npm.cmd run build`) or use **Command Prompt (`cmd`)**.
> - If any tool is not installed yet, download it from its official site (`adoptium.net` for Java 17/21, `maven.apache.org` for Maven, `nodejs.org` for Node.js, `dev.mysql.com/downloads/installer` for MySQL 8) and open a **new** PowerShell window afterward.

### Step 2: Clone the Repository
Choose a folder (for example your `Documents` folder) and clone the project:

```powershell
cd $HOME\Documents
git clone https://github.com/dhanush-babu-M/AI-Driven-Full-Stack-Application.git
cd AI-Driven-Full-Stack-Application\pathpilot
```

> All commands in Sections 12–20 assume your terminal is inside this `pathpilot` folder unless stated otherwise.

---

## 12. Environment Variables Setup

**What is an environment variable?** It is a configuration value (like a database password or secret key) stored outside the code so secrets are never accidentally uploaded to GitHub.

### 1. Create the backend `.env` file
Inside `pathpilot/`, copy `.env.example` to `.env`:

```powershell
Copy-Item .env.example .env
```

Open `.env` in any text editor and update at minimum:
- `DB_USERNAME` and `DB_PASSWORD` to match your MySQL user/password.
- `JWT_SECRET` to any random text string that is **at least 32 characters long**.

### 2. Create the frontend `.env.local` file
Inside `pathpilot/`:

```powershell
Copy-Item frontend\.env.example frontend\.env.local
```

This sets `VITE_API_URL=http://localhost:8080`, telling React where the Spring Boot server lives.

### Full Reference Table (from [`.env.example`](.env.example) & [`frontend/.env.example`](frontend/.env.example))

| Variable | Where | Default (`local` vs `prod`) | Purpose |
| --- | --- | --- | --- |
| `SPRING_PROFILES_ACTIVE` | Backend | `local,demo` in `.env.example` (`local` in `application.yml`) | Controls profile (`local`, `demo`, `prod`) |
| `PORT` | Backend | `8080` | Backend HTTP port |
| `DB_URL` | Backend | *(empty locally; derived from `DB_HOST/PORT/NAME`)* | Full JDBC URL (especially for cloud TLS MySQL) |
| `DB_HOST` / `DB_PORT` / `DB_NAME` | Backend | `127.0.0.1` / `3306` / `pathpilot` (`localhost` in `application-local.yml`) | MySQL host, port, and schema name |
| `DB_USERNAME` / `DB_PASSWORD` | Backend | Required in prod (`root` / empty in `application-local.yml`) | MySQL login credentials |
| `MYSQL_ROOT_PASSWORD` | Docker | Set in `.env` | Used only by `docker-compose.yml` MySQL container |
| `CORS_ALLOWED_ORIGINS` | Backend | `http://localhost:5173` *(required in `prod`)* | Comma-separated allowed browser origins |
| `JWT_SECRET` | Backend | Local fallback in `application-local.yml`; **required `>= 32` bytes in `prod`** | HS256 JWT signing secret |
| `JWT_EXPIRATION_MINUTES` | Backend | `30` | Default session cookie & JWT duration (`Remember me` uses `7` days) |
| `JWT_COOKIE_NAME` | Backend | `pathpilot_token` | `HttpOnly` cookie name |
| `JWT_COOKIE_SECURE` | Backend | `false` (`local`) / `true` (`prod`) | Requires HTTPS when `true` |
| `JWT_COOKIE_SAME_SITE` | Backend | `Lax` (`local`) / `None` (`prod`) | Must be `None` (with `Secure=true`) across different HTTPS domains |
| `AUTH_RATE_LIMIT_MAX` / `WINDOW_SECONDS` | Backend | `5` (`application.yml`) or `10` (`.env.example`) per `60s` | Per-IP login & register limit |
| `AI_RATE_LIMIT_MAX` / `WINDOW_SECONDS` | Backend | `10` per `60s` | Per-user AI endpoint limit |
| `GITHUB_TOKEN_ENCRYPTION_KEY` | Backend | Local fallback in `application-local.yml` | Encrypts optional user GitHub PATs (AES-256-GCM) |
| `LLM_PROVIDER` / `LLM_API_KEY` | Backend | `gemini` / *(empty)* | Google Gemini key; blank enables deterministic rule fallbacks |
| `LLM_MODEL` / `LLM_BASE_URL` | Backend | `gemini-3.5-flash-lite` / `https://generativelanguage.googleapis.com/v1beta` | Gemini endpoint & model override |
| `LLM_TIMEOUT_MS` / `LLM_MAX_RETRIES` | Backend | `15000` / `2` | LLM timeout and retry budget |
| `UPLOADS_DIR` | Backend | `./uploads` (`/app/uploads` in Docker) | Project screenshot storage directory |
| `SWAGGER_ENABLED` | Backend | `true` (`local` profile) / `false` (`prod`) | Controls `/swagger-ui.html` exposure |
| `VITE_API_URL` | Frontend | `http://localhost:8080` | Base URL for all frontend `fetch` calls |

---

## 13. Database Setup (MySQL 8)

> **Shortcut:** If you use **Docker Setup (Section 20)** instead, Docker automatically creates the MySQL 8 server and `pathpilot` database for you. Follow Section 13 only if running MySQL natively on Windows.

1. Make sure **MySQL Server 8** is running (check Windows **Services** for `MySQL80`, status **Running**).
2. Open **MySQL 8.0 Command Line Client** (or run `mysql -u root -p` in PowerShell) and enter your MySQL root password.
3. Run these SQL commands to create the empty database (and optional dedicated user matching `.env.example`):

```sql
CREATE DATABASE IF NOT EXISTS pathpilot CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'pathpilot'@'localhost' IDENTIFIED BY 'change_me_local_password';
GRANT ALL PRIVILEGES ON pathpilot.* TO 'pathpilot'@'localhost';
FLUSH PRIVILEGES;
```

*(Replace `change_me_local_password` with the same password you put in `.env` for `DB_PASSWORD`.)*

4. **Do NOT manually create any tables.** When the Spring Boot backend starts in Section 14, **Flyway** automatically runs `V1__init.sql` through `V12__performance_indexes.sql` to build all **21 tables** and verify them with Hibernate.

---

## 14. Backend Setup (Java and Spring Boot)

**Why a dedicated terminal?** The backend server must keep running in the background to answer API requests from React.

1. Open **Terminal 1 (Backend)** inside `pathpilot\`:
2. **Important for Windows + Maven**: `mvn spring-boot:run` does not automatically read a `.env` file on its own. Load your `.env` variables into this PowerShell session first:

```powershell
Get-Content .env | ForEach-Object {
  if ($_ -match '^\s*([^#][^=]*)\s*=\s*(.*)\s*$') {
    [Environment]::SetEnvironmentVariable($matches[1].Trim(), $matches[2].Trim(), 'Process')
  }
}
```

3. Move into the `backend` folder and start Spring Boot:

```powershell
cd backend
mvn spring-boot:run "-Dspring-boot.run.profiles=local,demo"
```

*(Use `"-Dspring-boot.run.profiles=local"` if you do **not** want the sample demo account created.)*

4. **Expected successful output:**
   - First run downloads Maven libraries (takes 1–2 minutes).
   - Flyway logs `Successfully applied 12 migrations to schema ...`.
   - Final lines show `Started PathPilotApplication in ... seconds` on port `8080`.
5. Quick verify: open `http://localhost:8080/api/health` in your browser. You should see JSON containing `"status":"UP"` and `"demoEnabled":true`.

---

## 15. Frontend Setup (React and Vite)

**Why a second terminal?** Leave Terminal 1 running the Java backend while Terminal 2 serves the React UI.

1. Open **Terminal 2 (Frontend)** inside `pathpilot\frontend`:

```powershell
cd frontend
npm install
npm run dev
```

2. **Expected successful output:**
   - `npm install` finishes downloading `node_modules`.
   - Vite prints:
     `VITE v7.3.8 ready in ... ms`
     `Local: http://localhost:5173/`

---

## 16. Running the Complete Application

With **both** Terminal 1 (Backend on `8080`) and Terminal 2 (Frontend on `5173`) running:

1. Open your browser to **`http://localhost:5173`**.
2. You will land on **`/login`** showing Login and Register side by side.
3. Either:
   - Fill out **Register** (Name, 10–15 digit phone, email, 8+ char password with letter & number) and then sign in, **or**
   - Click **Try Read-Only Demo Account** (visible when `demo` profile is enabled).
4. Press `Ctrl + K` (`Cmd + K` on Mac) inside the app anytime to open the **Command Palette** and search across your tasks, projects, jobs, coding logs, or jump directly to any page.
5. **To stop the servers:** Press `Ctrl + C` in both Terminal 1 and Terminal 2.

---

## 17. Demo Account Instructions

PathPilot includes a built-in demo seeder ([DemoDataSeeder.java](backend/src/main/java/com/pathpilot/progress/DemoDataSeeder.java)) that runs **only** when Spring profile `demo` is active (for example `local,demo` or `prod,demo`):

- **Email:** `demo@pathpilot.local`
- **Password:** `DemoUser123`

### Safety & Behavior Rules
- All seeded tasks, coding records, projects, milestones, and job applications are clearly fictional and labelled `(DEMO)`.
- Real personal phone numbers are never stored or returned (`AuthService` masks demo phone to `0000000000`).
- **Read-Only Protection**: [DemoReadOnlyFilter.java](backend/src/main/java/com/pathpilot/security/DemoReadOnlyFilter.java) blocks `POST`, `PUT`, `PATCH`, and `DELETE` requests (except `/api/auth/login` and `/api/auth/logout`) with HTTP `403` (`code: "DEMO_READ_ONLY"`), and [AppShell.jsx](frontend/src/layouts/AppShell.jsx) shows a global **`Demo data`** banner so no visitor can corrupt shared sample data.
- To register and edit your own data, register a personal account on `/login` (`role = USER`).

---

## 18. API Documentation

- **Written Reference**: [docs/api.md](docs/api.md) (all `15` REST controllers, request/response shapes, error JSON format), [docs/erd.md](docs/erd.md) (all `21` database tables), [docs/audit.md](docs/audit.md) (honest codebase audit & completion scores), and [docs/roadmap.md](docs/roadmap.md) (prioritized roadmap & task tracker).
- **Interactive Swagger UI** *(enabled automatically when the `local` profile is active)*:
  Visit **`http://localhost:8080/swagger-ui.html`** while the backend is running. OpenAPI JSON schema is at `http://localhost:8080/v3/api-docs`.
- In `prod` profile, Swagger UI is disabled (`SWAGGER_ENABLED=false`) for security.

---

## 19. Testing Instructions

### Backend Tests (JUnit 5 + MockMvc + JaCoCo)
Run inside `pathpilot\backend`:

```powershell
mvn test
```

> **Important Honesty Note:** Current automated backend integration tests (`*IntegrationTest`, `TwoUserIsolationTest`) exclude `DataSourceAutoConfiguration` and `FlywayAutoConfiguration` and use Mockito repository stubs rather than a live MySQL instance. Latest verified run (`2026-11-30`): **`101` tests passing (`0` failures, `0` skipped) across `33` suites** with **`79.2%` JaCoCo line coverage (`5318/6718` lines)** — inspect the visual coverage report by opening `backend\target\site\jacoco\index.html` in your browser.

To build the runnable backend JAR (`target\pathpilot-backend-0.0.1-SNAPSHOT.jar`):

```powershell
mvn package
```

### Frontend Tests & Production Build (Vitest + Vite)
Run inside `pathpilot\frontend`:

```powershell
npm test
npm run build
```

Latest verified run (`2026-11-30`): **`6` suites / `10` tests passing** (`LoginPage`, `AiModals`, `PracticeFormModal`, `ActivitySummarySection`/`ProgressRing`, `Sidebar`, `TopBar`/`CommandPalette`), and `vite build` cleanly generated `817` modules into `frontend\dist\`.

---

## 20. Docker Setup

If you have **Docker Desktop** installed and running, you can launch **MySQL 8.0 + Spring Boot Backend** together without installing MySQL directly on Windows:

1. In `pathpilot\`, create `.env` (`Copy-Item .env.example .env`) and change the placeholder passwords/secrets inside `.env`.
2. Start MySQL and the backend container:

```powershell
docker compose up --build -d
```

3. Check health (wait ~30–60 seconds for MySQL + Flyway + Spring Boot startup):

```powershell
Invoke-RestMethod http://localhost:8080/api/health
```

4. Start the frontend separately in Terminal 2 (`cd frontend; npm install; npm run dev`), or build the optional Nginx frontend image ([frontend/Dockerfile](frontend/Dockerfile)):

```powershell
docker build -t pathpilot-frontend ./frontend
docker run -p 3000:80 pathpilot-frontend
```

5. Stop containers cleanly:

```powershell
docker compose down
```

*(Note: Keep your data safe — `docker compose down` preserves the MySQL volume; `docker compose down -v` deletes it.)*

---

## 21. AI Integration Setup (Gemini)

PathPilot's AI features (**Dashboard Recommendation**, **Job Description Skill-Gap Analyzer**, **Monthly Summary**, and **Ask AI Agent**) are **optional** — if you leave `LLM_API_KEY` empty, deterministic rule engines ([RuleRecommendationEngine.java](backend/src/main/java/com/pathpilot/ai/RuleRecommendationEngine.java), [RuleJdAnalyzer.java](backend/src/main/java/com/pathpilot/ai/RuleJdAnalyzer.java), and [AgentService.java](backend/src/main/java/com/pathpilot/ai/AgentService.java)) power every AI feature offline cleanly.

To enable Google Gemini responses:
1. Create a Gemini API key in Google AI Studio (`aistudio.google.com`).
2. Add it **only** to your local `.env` (or cloud host Secret Manager):
   ```env
   LLM_PROVIDER=gemini
   LLM_API_KEY=your_key_here
   LLM_MODEL=gemini-3.5-flash-lite
   ```
3. Restart the backend. The frontend never accesses `LLM_API_KEY` directly; all calls go through Java (`GeminiLlmClient`), are rate-limited (`10` req/`60s` per user), cached (`AiCacheService`), and validated (`MonthlySummaryGrounder`). See [docs/ai.md](docs/ai.md) for full details.

---

## 22. GitHub Integration Setup

You can import GitHub commits, pull requests, issues, and repositories onto the **Coding Activity** page (`/app/coding`):

1. **Without a token (Public events only, 60 requests/hr)**:
   Go to `/app/coding` -> **External Profiles** -> click **Connect GitHub** -> enter your GitHub username and click **Save & Sync**.
2. **With an optional Personal Access Token (Private + Public events, 5,000 requests/hr)**:
   - Make sure `GITHUB_TOKEN_ENCRYPTION_KEY` is set in `.env` (or rely on the local fallback in `application-local.yml`).
   - Create a fine-grained read-only PAT on GitHub (`Settings -> Developer settings -> Personal access tokens`).
   - Paste it into the Connect GitHub modal inside PathPilot.
   - [TokenEncryptionService.java](backend/src/main/java/com/pathpilot/security/TokenEncryptionService.java) encrypts the token with **AES-256-GCM** before saving to `connected_accounts` and never sends the token back to the browser.
   - [GitHubSyncScheduler.java](backend/src/main/java/com/pathpilot/github/GitHubSyncScheduler.java) also syncs enabled accounts automatically at `02:00` and `14:00` using conditional `ETag` requests.

*Note on LeetCode / CodingBat:* Neither platform provides a public sync API, so PathPilot stores them strictly as profile links and manual practice logs (never web scraping).

---

## 23. Troubleshooting Common Errors

| Error / Symptom | Cause | Fix |
| --- | --- | --- |
| `npm.ps1 cannot be loaded because running scripts is disabled` | Windows PowerShell script execution policy | Use `npm.cmd` (`npm.cmd install`, `npm.cmd run dev`, `npm.cmd test`) instead of `npm`, or run in Command Prompt |
| `Communications link failure` / port `3306` connection refused | MySQL Server is not running (or Docker is not started) | Start `MySQL80` in Windows Services, or run `docker compose up -d mysql` |
| `Access denied for user 'root'@'localhost'` or Flyway error | `.env` wasn't loaded into PowerShell, so Maven used empty `application-local.yml` password | Run the PowerShell `.env` loader snippet from Section 14 before `mvn spring-boot:run`, or match MySQL password |
| `JWT_SECRET must be configured and at least 32 bytes long` | Starting with `prod` profile without setting a `>= 32` character `JWT_SECRET` | Set a `32+` character `JWT_SECRET` environment variable |
| CORS error / Login succeeds but user immediately logs out | `CORS_ALLOWED_ORIGINS` mismatch, or cross-domain HTTPS cookies using `SameSite=Lax` | Set `CORS_ALLOWED_ORIGINS` to your exact frontend URL (no trailing `/`), and use `JWT_COOKIE_SECURE=true` + `JWT_COOKIE_SAME_SITE=None` across separate HTTPS domains |
| `Failed to delete ...\target\...` during `mvn clean` on Windows | OneDrive sync/antivirus lock on `backend\target\` | Run `mvn test` or `mvn package` instead of `mvn clean`, or pause OneDrive syncing on the folder |
| Screenshot upload fails (`FILE_TOO_LARGE` / `INVALID_FILE_TYPE`) | File > `2 MB` or not real PNG/JPG/WebP bytes | Resize image under `2 MB` and use genuine PNG/JPG/WebP files |
| Browser reminders don't pop up when tab is closed | Reminders use Web Notifications inside active open browser tabs | Keep a PathPilot tab open and grant Browser Notification permission in `/app/settings` |

---

## 24. Security and Privacy

- **Password Storage**: Hashed exclusively with BCrypt (`BCryptPasswordEncoder`).
- **Authentication**: Signed HS256 JWT stored in `HttpOnly` cookies (never `localStorage`), constant-time HMAC signature checks, and `Remember me` (`7`-day) vs standard (`30`-minute) lifetimes.
- **Tenant Isolation**: Every protected query filters strictly by `CurrentUser.id()` extracted from the verified cookie (`TwoUserIsolationTest` tests cross-user isolation across all modules including `/api/search`).
- **Encryption & Upload Safety**: GitHub PATs encrypted with AES-256-GCM; screenshot uploads validate magic bytes, extensions, size (`2 MB`), and UUID filenames stored outside web static folders; external URLs validated for `http://`/`https://` schemes (`UrlValidationUtil`).
- **Rate Limits & Error Hygiene**: Sliding-window rate limiters on `/api/auth/login`, `/api/auth/register`, and `/api/ai/**` (`RateLimitFilterTest`), security response headers (`X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `Referrer-Policy`), and uniform `ApiErrorResponse` without stack traces.

---

## 25. Current Development Status

| Area | Current Status |
| --- | --- |
| **Backend (`135` classes, `15` controllers)** | Implemented; compiles with `0` warnings (`101/101` tests, `79.2%` JaCoCo line coverage) |
| **Frontend (`React 18`, `Vite 7`)** | Implemented across all pages + Command Palette; `10/10` Vitest/RTL tests across `6` suites and Vite build pass |
| **Database (`V1`–`V12` Flyway, `21` tables)** | Migrations & indexes written cleanly; **not yet verified against a live MySQL instance on this machine** (local MySQL `3306` & Docker unavailable here) |
| **AI & GitHub Integrations** | Tested with mocked `LlmClient` and `GitHubClient`; **live API calls unverified until real keys/tokens are supplied** |
| **Cloud Hosting** | Deployment blueprints ([render.yaml](render.yaml), [vercel.json](frontend/vercel.json), [public/_redirects](frontend/public/_redirects), [application-prod.yml](backend/src/main/resources/application-prod.yml)) prepared; **not yet deployed to live cloud URLs** |

See [PROGRESS.md](PROGRESS.md) for the granular phase-by-phase checklist.

---

## 26. Future Improvements

- Persistent cloud object storage (AWS S3 or Cloudflare R2) for project screenshots so uploads survive stateless container restarts.
- Redis-backed distributed rate limiting and AI caching for multi-instance backend scaling.
- Persistent multi-turn AI agent conversation history (`ai_conversations` table).
- Real-MySQL Testcontainers integration suite and Playwright end-to-end tests in GitHub Actions ([.github/workflows/ci.yml](.github/workflows/ci.yml)).
- Background email/Web Push delivery for reminders and outbound password reset emails.

---

## 27. Deployment Guide

A production deployment configuration is pre-built for **Vercel** (Frontend) + **Render Docker** (Backend) + **TiDB Cloud Starter** (MySQL 8.0-compatible serverless):

1. **Database (TiDB Cloud Starter)**: Create a free serverless cluster -> create database `pathpilot` -> note the TLS JDBC connection string (`DB_URL`), username (`DB_USERNAME`), and password (`DB_PASSWORD`).
2. **Backend (Render)**:
   - Connect your GitHub repository to Render using [render.yaml](render.yaml) (or a Docker Web Service pointing to `backend/Dockerfile`, Health Check `/api/health`).
   - Add your secret env vars in Render's dashboard: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, random `>= 32`-byte `JWT_SECRET`, `CORS_ALLOWED_ORIGINS=https://<your-vercel-domain>`, and optional `LLM_API_KEY` / `GITHUB_TOKEN_ENCRYPTION_KEY`.
   - Confirm `JWT_COOKIE_SECURE=true` and `JWT_COOKIE_SAME_SITE=None` when frontend and backend use separate HTTPS domains.
3. **Frontend (Vercel)**:
   - Import the repository -> set **Root Directory** to `frontend` -> framework **Vite** -> build command `npm run build` -> output `dist` ([frontend/vercel.json](frontend/vercel.json) handles SPA routing).
   - Set `VITE_API_URL=https://<your-render-service>.onrender.com` and deploy.
4. **Live Smoke Test**: Check `https://<backend>/api/health`, register a new user, test login + welcome + planner + coding + project/job + monthly report + AI fallback, and verify the read-only demo banner.

---

## 28. Contribution Guidelines

1. Fork or branch from `main`.
2. Keep frontend tokens inside [frontend/src/theme/tokens.css](frontend/src/theme/tokens.css) and follow existing domain package separation (`controller` -> `service` -> `repository`).
3. Never commit `.env` files, real API keys, tokens, or personal data.
4. Add unit/integration tests for any new service or endpoint and ensure all checks pass before opening a pull request:
   - `cd backend && mvn test`
   - `cd frontend && npm test && npm run build`
5. Update [docs/api.md](docs/api.md), [docs/erd.md](docs/erd.md), or [PROGRESS.md](PROGRESS.md) when changing endpoints, schema migrations, or milestone status.

---

## 29. License

This project is licensed under the **MIT License** — see [LICENSE](LICENSE) for details.
