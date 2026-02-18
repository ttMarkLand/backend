ALTER TABLE user_course_unit_progress
  ADD COLUMN last_seen_sec INT NOT NULL DEFAULT 0 AFTER last_position_sec,
  ADD COLUMN last_client_epoch_ms BIGINT NULL AFTER last_seen_sec;