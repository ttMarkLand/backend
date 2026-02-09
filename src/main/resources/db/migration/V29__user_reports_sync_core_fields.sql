-- V29: Sync user_reports core fields to match production schema.
-- - Adds missing columns only (idempotent)
-- - Adds FK(user_reports.course_id -> courses.id) only if missing
-- - Does NOT add CHECK constraint (enforced in backend)

DELIMITER $$

DROP PROCEDURE IF EXISTS sp_sync_user_reports_v29 $$
CREATE PROCEDURE sp_sync_user_reports_v29()
BEGIN
  -- Helper: add a column if it does not exist
  IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'user_reports'
      AND COLUMN_NAME = 'course_id'
  ) THEN
    ALTER TABLE user_reports ADD COLUMN course_id BIGINT NULL AFTER post_id;
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'user_reports'
      AND COLUMN_NAME = 'reason_detail'
  ) THEN
    ALTER TABLE user_reports ADD COLUMN reason_detail VARCHAR(50) NULL AFTER reason;
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'user_reports'
      AND COLUMN_NAME = 'policy_agreed'
  ) THEN
    ALTER TABLE user_reports ADD COLUMN policy_agreed TINYINT(1) NOT NULL DEFAULT 0;
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'user_reports'
      AND COLUMN_NAME = 'policy_agreed_at'
  ) THEN
    ALTER TABLE user_reports ADD COLUMN policy_agreed_at DATETIME NULL;
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'user_reports'
      AND COLUMN_NAME = 'status'
  ) THEN
    ALTER TABLE user_reports ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'PENDING';
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'user_reports'
      AND COLUMN_NAME = 'handled_by_admin_id'
  ) THEN
    ALTER TABLE user_reports ADD COLUMN handled_by_admin_id BIGINT NULL;
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'user_reports'
      AND COLUMN_NAME = 'handled_at'
  ) THEN
    ALTER TABLE user_reports ADD COLUMN handled_at DATETIME NULL;
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'user_reports'
      AND COLUMN_NAME = 'admin_memo'
  ) THEN
    ALTER TABLE user_reports ADD COLUMN admin_memo TEXT NULL;
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'user_reports'
      AND COLUMN_NAME = 'action_type'
  ) THEN
    ALTER TABLE user_reports ADD COLUMN action_type VARCHAR(30) NULL;
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'user_reports'
      AND COLUMN_NAME = 'action_ref_id'
  ) THEN
    ALTER TABLE user_reports ADD COLUMN action_ref_id BIGINT NULL;
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'user_reports'
      AND COLUMN_NAME = 'dedupe_key'
  ) THEN
    ALTER TABLE user_reports ADD COLUMN dedupe_key VARCHAR(120) NULL;
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'user_reports'
      AND COLUMN_NAME = 'created_ip'
  ) THEN
    ALTER TABLE user_reports ADD COLUMN created_ip VARCHAR(45) NULL;
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'user_reports'
      AND COLUMN_NAME = 'user_agent'
  ) THEN
    ALTER TABLE user_reports ADD COLUMN user_agent VARCHAR(255) NULL;
  END IF;

  -- Add FK only if missing
  IF NOT EXISTS (
    SELECT 1
    FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'user_reports'
      AND COLUMN_NAME = 'course_id'
      AND REFERENCED_TABLE_NAME IS NOT NULL
  ) THEN
    ALTER TABLE user_reports
      ADD CONSTRAINT fk_user_reports_course
      FOREIGN KEY (course_id) REFERENCES courses(id);
  END IF;

END $$

-- Execute and cleanup (so we don't leave stored procedure behind)
CALL sp_sync_user_reports_v29() $$
DROP PROCEDURE sp_sync_user_reports_v29 $$

DELIMITER ;
