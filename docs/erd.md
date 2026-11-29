# PathPilot — Database Entity Relationship Diagram (ERD)

> All timestamps are stored in **UTC** (`DATETIME(6)`), and each user's local time zone is stored in `user_profiles.time_zone`.  
> Every table except `users` contains a `user_id` foreign key referencing `users(id)` so all queries remain strictly isolated per user.  
> Updated through Flyway migration `V12__performance_indexes.sql`.

---

## Mermaid ERD

```mermaid
erDiagram
    users ||--|| user_profiles : "has profile"
    users ||--o{ tasks : "owns"
    users ||--o{ goals : "sets"
    users ||--o{ weekly_reviews : "reflects"
    users ||--o{ daily_logs : "records"
    users ||--o{ learning_records : "logs"
    users ||--o{ coding_activities : "logs"
    users ||--o{ github_events : "imports"
    users ||--o{ projects : "builds"
    users ||--o{ project_milestones : "owns"
    users ||--o{ project_worklogs : "owns"
    users ||--o{ project_media : "uploads"
    users ||--o{ job_applications : "tracks"
    users ||--o{ job_status_history : "owns"
    users ||--o{ job_followups : "schedules"
    users ||--o{ connected_accounts : "links"
    users ||--o{ monthly_reports : "generates"
    users ||--o{ ai_proposals : "reviews"
    users ||--|| notification_preferences : "configures"
    users ||--o{ record_history : "audits"

    goals ||--o{ tasks : "groups (optional)"
    projects ||--o{ project_milestones : "has"
    projects ||--o{ project_worklogs : "has"
    projects ||--o{ project_media : "attaches"
    job_applications ||--o{ job_status_history : "tracks changes"
    job_applications ||--o{ job_followups : "has followups"
    connected_accounts ||--o{ github_events : "source account (optional)"

    users {
        BIGINT id PK
        VARCHAR email UK
        VARCHAR phone UK
        VARCHAR password_hash
        VARCHAR role
        BOOLEAN is_active
        DATETIME created_at_utc
        DATETIME updated_at_utc
    }

    user_profiles {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR full_name
        VARCHAR target_role
        TEXT target_roles_json
        VARCHAR time_zone
        TEXT bio
        VARCHAR portfolio_url
        VARCHAR github_url
        VARCHAR github_username
        VARCHAR linkedin_url
        VARCHAR coding_profile_url
        VARCHAR leetcode_url
        VARCHAR codingbat_url
        TEXT skills_json
        TEXT learning_targets_json
        DATETIME created_at_utc
        DATETIME updated_at_utc
    }

    tasks {
        BIGINT id PK
        BIGINT user_id FK
        BIGINT goal_id FK
        VARCHAR title
        TEXT description
        DATE task_date
        TIME start_time
        TIME end_time
        VARCHAR status
        VARCHAR category
        INT priority
        INT duration_minutes
        TEXT notes
        BIGINT carried_from_task_id
        DATE rescheduled_to_date
        BIGINT rescheduled_to_task_id
        BOOLEAN reminder_enabled
        TIME reminder_time
        DATETIME reminder_at_utc
        VARCHAR data_source
        DATETIME created_at_utc
        DATETIME updated_at_utc
        DATETIME deleted_at_utc
    }

    goals {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR title
        VARCHAR category
        INT target_count
        INT done_count
        TEXT description
        VARCHAR period_type
        DATE start_date
        DATE target_date
        VARCHAR status
        BIGINT carried_from_goal_id
        VARCHAR data_source
        DATETIME created_at_utc
        DATETIME updated_at_utc
        DATETIME deleted_at_utc
    }

    weekly_reviews {
        BIGINT id PK
        BIGINT user_id FK
        DATE week_start_date
        DATE week_end_date
        TEXT what_went_well
        TEXT carry_forward_notes
        DATETIME created_at_utc
        DATETIME updated_at_utc
    }

    daily_logs {
        BIGINT id PK
        BIGINT user_id FK
        DATE log_date
        VARCHAR day_status
        TEXT reflection_note
        VARCHAR data_source
        DATETIME created_at_utc
        DATETIME updated_at_utc
    }

    learning_records {
        BIGINT id PK
        BIGINT user_id FK
        DATE record_date
        VARCHAR topic
        INT minutes_spent
        TEXT notes
        VARCHAR data_source
        DATETIME created_at_utc
        DATETIME updated_at_utc
    }

    coding_activities {
        BIGINT id PK
        BIGINT user_id FK
        DATE activity_date
        VARCHAR platform
        INT problems_solved
        INT minutes_spent
        VARCHAR problem_title
        VARCHAR topic
        VARCHAR difficulty
        VARCHAR result
        VARCHAR reference_url
        TEXT notes
        VARCHAR data_source
        DATETIME created_at_utc
        DATETIME updated_at_utc
        DATETIME deleted_at_utc
    }

    connected_accounts {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR provider
        VARCHAR username_or_handle
        VARCHAR profile_url
        BOOLEAN sync_enabled
        TEXT encrypted_token
        VARCHAR etag
        DATETIME last_synced_at_utc
        VARCHAR last_sync_status
        TEXT last_sync_error
        DATETIME created_at_utc
        DATETIME updated_at_utc
    }

    github_events {
        BIGINT id PK
        BIGINT user_id FK
        BIGINT connected_account_id FK
        VARCHAR external_event_id
        VARCHAR event_type
        VARCHAR repo_name
        DATE event_date
        DATETIME occurred_at_utc
        TEXT payload_summary
        INT commit_count
        VARCHAR html_url
        VARCHAR data_source
        DATETIME created_at_utc
    }

    projects {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR title
        VARCHAR icon
        TEXT description
        VARCHAR tech_stack
        VARCHAR repo_url
        VARCHAR live_url
        VARCHAR status
        DATE start_date
        DATE target_date
        VARCHAR data_source
        DATETIME created_at_utc
        DATETIME updated_at_utc
        DATETIME deleted_at_utc
    }

    project_milestones {
        BIGINT id PK
        BIGINT user_id FK
        BIGINT project_id FK
        VARCHAR title
        DATE due_date
        DATE completed_date
        VARCHAR status
        INT sort_order
        TEXT notes
        VARCHAR data_source
        DATETIME created_at_utc
        DATETIME updated_at_utc
        DATETIME deleted_at_utc
    }

    project_worklogs {
        BIGINT id PK
        BIGINT user_id FK
        BIGINT project_id FK
        DATE work_date
        INT minutes_spent
        TEXT summary
        VARCHAR data_source
        DATETIME created_at_utc
        DATETIME updated_at_utc
        DATETIME deleted_at_utc
    }

    project_media {
        BIGINT id PK
        BIGINT user_id FK
        BIGINT project_id FK
        VARCHAR media_type
        VARCHAR stored_filename
        VARCHAR original_filename
        VARCHAR content_type
        BIGINT file_size_bytes
        VARCHAR video_url
        VARCHAR caption
        DATETIME created_at_utc
    }

    job_applications {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR company_name
        VARCHAR role_title
        VARCHAR status
        DATE applied_date
        VARCHAR job_url
        TEXT job_description
        VARCHAR location
        VARCHAR source
        TEXT notes
        TEXT recruiter_notes
        DATE followup_date
        DATE interview_date
        TEXT prep_checklist_json
        TEXT ai_jd_analysis_json
        DATETIME ai_jd_analyzed_at_utc
        VARCHAR data_source
        DATETIME created_at_utc
        DATETIME updated_at_utc
        DATETIME deleted_at_utc
    }

    job_status_history {
        BIGINT id PK
        BIGINT user_id FK
        BIGINT job_application_id FK
        VARCHAR previous_status
        VARCHAR new_status
        DATE changed_date
        TEXT note
        DATETIME changed_at_utc
    }

    job_followups {
        BIGINT id PK
        BIGINT user_id FK
        BIGINT job_application_id FK
        DATE due_date
        VARCHAR note
        VARCHAR status
        DATETIME completed_at_utc
        TIME reminder_time
        DATETIME reminder_at_utc
        DATETIME created_at_utc
        DATETIME updated_at_utc
        DATETIME deleted_at_utc
    }

    monthly_reports {
        BIGINT id PK
        BIGINT user_id FK
        CHAR report_month
        INT planned_tasks
        INT completed_tasks
        INT coding_days
        INT learning_days
        DECIMAL task_completion_rate
        DECIMAL coding_activity_rate
        TEXT summary_notes
        TEXT ai_summary_json
        DATETIME ai_summary_generated_at_utc
        LONGTEXT snapshot_json
        VARCHAR source_hash
        DATETIME last_recomputed_at_utc
        BOOLEAN snapshot_closed
        VARCHAR data_source
        DATETIME generated_at_utc
    }

    ai_proposals {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR target_entity
        VARCHAR proposal_type
        VARCHAR title
        JSON proposed_payload
        VARCHAR status
        VARCHAR data_source
        DATE proposal_date
        DATETIME created_at_utc
        DATETIME reviewed_at_utc
    }

    notification_preferences {
        BIGINT id PK
        BIGINT user_id FK
        BOOLEAN daily_reminder_enabled
        TIME daily_reminder_time
        BOOLEAN weekly_digest_enabled
        BOOLEAN monthly_report_ready_enabled
        BOOLEAN browser_enabled
        INT lead_minutes
        TIME quiet_hours_start
        TIME quiet_hours_end
        DATETIME created_at_utc
        DATETIME updated_at_utc
    }

    record_history {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR entity_type
        BIGINT entity_id
        VARCHAR action_type
        VARCHAR actor_source
        DATE record_date
        TEXT change_summary
        DATETIME created_at_utc
    }
```

---

## One-Line Explanation of Every Table (21 Tables across V1–V12)

| # | Table | Purpose |
|---|---|---|
| 1 | `users` | Stores registered user login accounts with unique email/phone and BCrypt password hashes. |
| 2 | `user_profiles` | Stores display name, time zone, target roles, skill levels, HTTPS links, and per-technology learning targets. |
| 3 | `tasks` | Stores planned daily/weekly/monthly tasks with status, reminder schedule, carry-forward links, and soft-delete timestamp. |
| 4 | `goals` | Stores weekly and monthly goals with category, target/done counts, carry-forward link, and soft-delete timestamp. |
| 5 | `weekly_reviews` | Stores per-week reflection notes (`what_went_well`, `carry_forward_notes`). |
| 6 | `daily_logs` | Stores explicit daily check-ins (confirmed `REST_DAY` or reflection notes) so unlogged days remain `"UNRECORDED"`. |
| 7 | `learning_records` | Stores dated study/learning sessions (topic + minutes spent) used in Daily Planner and Monthly Reports. |
| 8 | `coding_activities` | Stores manual coding practice logs (platform, topic, difficulty, result, problems solved, minutes, reference link). |
| 9 | `connected_accounts` | Stores external platform handles (GitHub), ETag sync state, and optional AES-GCM encrypted tokens. |
| 10 | `github_events` | Stores official GitHub activity imported via REST API (`IMPORTED`) with commit counts and deduplication key. |
| 11 | `projects` | Stores portfolio/personal projects with icon, tech stack, links, status, and soft-delete timestamp. |
| 12 | `project_milestones` | Stores planned and completed milestones per project (`completed_date`, `due_date`) for `ProgressCalculator`. |
| 13 | `project_worklogs` | Stores dated work entries and minutes invested in each project. |
| 14 | `project_media` | Stores validated screenshot metadata (stored outside web root with UUID filenames) and demo video URLs. |
| 15 | `job_applications` | Stores job applications, plain-text sanitized job descriptions, prep checklists, and saved AI JD analyses. |
| 16 | `job_status_history` | Stores every status transition on a job application with UTC timestamp. |
| 17 | `job_followups` | Stores scheduled follow-up reminders linked to job applications with UTC `reminder_at_utc`. |
| 18 | `monthly_reports` | Stores cached reproducible `yyyy-MM` snapshots (`snapshot_json`, `source_hash`, `last_recomputed_at_utc`, `snapshot_closed`) and saved AI summaries. |
| 19 | `ai_proposals` | Stores AI-suggested task proposals (`PENDING`, `APPROVED`, `REJECTED`) so AI never mutates records without approval. |
| 20 | `notification_preferences` | Stores browser notification opt-in, lead minutes, and quiet hours per user. |
| 21 | `record_history` | Stores an audit log of creations, edits, reschedules, deletions, and approved AI changes per user. |
