-- PathPilot V12: Performance composite indexes for N+1 prevention, Approval Inbox, and history lookups.

ALTER TABLE tasks
    ADD INDEX idx_tasks_user_goal (user_id, goal_id, deleted_at_utc);

ALTER TABLE project_milestones
    ADD INDEX idx_project_milestones_user_active_due (user_id, deleted_at_utc, due_date);

ALTER TABLE project_worklogs
    ADD INDEX idx_project_worklogs_user_active_date (user_id, deleted_at_utc, work_date);

ALTER TABLE ai_proposals
    ADD INDEX idx_ai_proposals_user_status_created (user_id, status, created_at_utc);

ALTER TABLE record_history
    ADD INDEX idx_record_history_user_entity (user_id, entity_type, entity_id, created_at_utc);
