CREATE TABLE learning_skills (
  id BIGINT NOT NULL AUTO_INCREMENT,
  course_id BIGINT NOT NULL,
  skill VARCHAR(30) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_learning_skills_course_skill (course_id, skill),
  KEY idx_learning_skills_course (course_id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;

ALTER TABLE learning_skills
  ADD CONSTRAINT fk_learning_skills_course
  FOREIGN KEY (course_id) REFERENCES courses(id)
  ON DELETE CASCADE
  ON UPDATE RESTRICT;