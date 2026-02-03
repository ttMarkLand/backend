ALTER TABLE courses_curriculum
  MODIFY COLUMN sort_order BIGINT NOT NULL;

ALTER TABLE course_sections
  MODIFY COLUMN sort_order BIGINT NOT NULL;

ALTER TABLE course_sections
  DROP COLUMN description;

ALTER TABLE courses_curriculum
  DROP COLUMN description;