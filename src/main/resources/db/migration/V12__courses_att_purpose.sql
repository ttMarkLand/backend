ALTER TABLE course_att
  ADD COLUMN att_purpose VARCHAR(50) NULL,
  ADD COLUMN course_id BIGINT NOT NULL;

CREATE INDEX idx_course_att_course ON course_att (course_id);

ALTER TABLE course_att
  ADD CONSTRAINT fk_course_att_course
  FOREIGN KEY (course_id) REFERENCES courses (id);