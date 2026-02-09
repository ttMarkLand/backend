-- V31: indexes + unique constraint for admin/report performance
-- - Safe against "already exists" (checks information_schema first)
-- - Unique on dedupe_key is added only if no duplicates exist

DELIMITER $$

DROP PROCEDURE IF EXISTS sp_user_reports_v31 $$
CREATE PROCEDURE sp_user_reports_v31()
BEGIN
  -- 1) UNIQUE(dedupe_key) - only if constraint not exists and data has no duplicates
  IF NOT EXISTS (
    SELECT 1
    FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'user_reports'
      AND CONSTRAINT_TYPE = 'UNIQUE'
      AND CONSTRAINT_NAME = 'uq_user_reports_dedupe_key'
  ) THEN
    -- prevent failure if duplicates exist
    IF NOT EXISTS (
      SELECT 1
      FROM user_reports
      WHERE dedupe_key IS NOT NULL
      GROUP BY dedupe_key
      HAVING COUNT(*) > 1
      LIMIT 1
    ) THEN
      ALTER TABLE user_reports
        ADD CONSTRAINT uq_user_reports_dedupe_key UNIQUE (dedupe_key);
    END IF;
  END IF;

  -- Helper: create index if not exists
  -- user_reports indexes
  IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'user_reports'
      AND INDEX_NAME = 'idx_user_reports_created_at'
  ) THEN
    CREATE INDEX idx_user_reports_created_at ON user_reports(created_at);
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'user_reports'
      AND INDEX_NAME = 'idx_user_reports_status_created_at'
  ) THEN
    CREATE INDEX idx_user_reports_status_created_at ON user_reports(status, created_at);
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'user_reports'
      AND INDEX_NAME = 'idx_user_reports_reporter_id'
  ) THEN
    CREATE INDEX idx_user_reports_reporter_id ON user_reports(reporter_id);
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'user_reports'
      AND INDEX_NAME = 'idx_user_reports_post_id'
  ) THEN
    CREATE INDEX idx_user_reports_post_id ON user_reports(post_id);
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'user_reports'
      AND INDEX_NAME = 'idx_user_reports_target_id'
  ) THEN
    CREATE INDEX idx_user_reports_target_id ON user_reports(target_id);
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'user_reports'
      AND INDEX_NAME = 'idx_user_reports_course_id'
  ) THEN
    CREATE INDEX idx_user_reports_course_id ON user_reports(course_id);
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'user_reports'
      AND INDEX_NAME = 'idx_user_reports_reason'
  ) THEN
    CREATE INDEX idx_user_reports_reason ON user_reports(reason);
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'user_reports'
      AND INDEX_NAME = 'idx_user_reports_reason_detail'
  ) THEN
    CREATE INDEX idx_user_reports_reason_detail ON user_reports(reason_detail);
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'user_reports'
      AND INDEX_NAME = 'idx_user_reports_handled_by'
  ) THEN
    CREATE INDEX idx_user_reports_handled_by ON user_reports(handled_by_admin_id);
  END IF;

  IF NOT EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'user_reports'
      AND INDEX_NAME = 'idx_user_reports_handled_at'
  ) THEN
    CREATE INDEX idx_user_reports_handled_at ON user_reports(handled_at);
  END IF;

  -- evidence indexes (only if table exists)
  IF EXISTS (
    SELECT 1 FROM INFORMATION_SCHEMA.TABLES
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'user_report_evidences'
  ) THEN
    IF NOT EXISTS (
      SELECT 1 FROM INFORMATION_SCHEMA.STATISTICS
      WHERE TABLE_SCHEMA = DATABASE()
        AND TABLE_NAME = 'user_report_evidences'
        AND INDEX_NAME = 'idx_report_evidences_report_id'
    ) THEN
      CREATE INDEX idx_report_evidences_report_id ON user_report_evidences(report_id);
    END IF;

    IF NOT EXISTS (
      SELECT 1 FROM INFORMATION_SCHEMA.STATISTICS
      WHERE TABLE_SCHEMA = DATABASE()
        AND TABLE_NAME = 'user_report_evidences'
        AND INDEX_NAME = 'idx_report_evidences_target'
    ) THEN
      CREATE INDEX idx_report_evidences_target ON user_report_evidences(target_type, target_id);
    END IF;
  END IF;

END $$

CALL sp_user_reports_v31() $$
DROP PROCEDURE sp_user_reports_v31 $$

DELIMITER ;
