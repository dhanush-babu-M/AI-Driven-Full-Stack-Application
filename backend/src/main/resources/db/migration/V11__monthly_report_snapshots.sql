-- PathPilot V11: Reproducible monthly_reports snapshots and per-technology learning targets on user_profiles.

ALTER TABLE monthly_reports
    ADD COLUMN snapshot_json LONGTEXT NULL AFTER ai_summary_generated_at_utc,
    ADD COLUMN source_hash VARCHAR(64) NULL AFTER snapshot_json,
    ADD COLUMN last_recomputed_at_utc DATETIME(6) NULL AFTER source_hash,
    ADD COLUMN snapshot_closed BOOLEAN NOT NULL DEFAULT FALSE AFTER last_recomputed_at_utc;

ALTER TABLE user_profiles
    ADD COLUMN learning_targets_json TEXT NULL AFTER target_roles_json;
