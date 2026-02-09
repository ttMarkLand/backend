CREATE TABLE IF NOT EXISTS user_report_evidences (
  id BIGINT NOT NULL AUTO_INCREMENT,
  report_id BIGINT NOT NULL,

  -- POST/USER/COURSE
  target_type VARCHAR(20) NOT NULL,
  target_id BIGINT NOT NULL,

  -- 스냅샷(작성자/내용)
  author_id BIGINT NULL,
  author_nickname VARCHAR(80) NULL,

  content_title VARCHAR(255) NULL,
  content_text TEXT NULL,
  content_url VARCHAR(500) NULL,

  -- 첨부 증거 (선택)
  attachments_json JSON NULL,

  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

  PRIMARY KEY (id),

  KEY idx_user_report_evidences_report_id (report_id),
  KEY idx_user_report_evidences_target (target_type, target_id),

  CONSTRAINT fk_user_report_evidences_report
    FOREIGN KEY (report_id) REFERENCES user_reports(id)
    ON DELETE CASCADE
) ENGINE=InnoDB;