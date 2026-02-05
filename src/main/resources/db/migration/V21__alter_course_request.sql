ALTER TABLE course_requests
  CHANGE COLUMN description reason VARCHAR(300) NULL;

ALTER TABLE course_requests
  ADD COLUMN user_id BIGINT NOT NULL,
  ADD COLUMN processed_by BIGINT NULL;

ALTER TABLE course_requests
  ADD INDEX idx_course_requests_user (user_id),
  ADD INDEX idx_course_requests_processed_by (processed_by);

ALTER TABLE course_requests
  ADD CONSTRAINT fk_course_requests_user
    FOREIGN KEY (user_id) REFERENCES users(id)
    ON DELETE RESTRICT ON UPDATE RESTRICT,
  ADD CONSTRAINT fk_course_requests_processed_by
    FOREIGN KEY (processed_by) REFERENCES users(id)
    ON DELETE RESTRICT ON UPDATE RESTRICT;

