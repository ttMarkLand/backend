CREATE TABLE course_wishlist (
  id BIGINT NOT NULL AUTO_INCREMENT,

  -- FK 컬럼(쓰기용) : FK 제약은 아래 ALTER에서 일괄 추가
  user_id BIGINT NOT NULL,
  course_id BIGINT NOT NULL,

  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  PRIMARY KEY (id),

  CONSTRAINT uk_course_wishlist_user_course UNIQUE (user_id, course_id),

  INDEX idx_course_wishlist_user (user_id),
  INDEX idx_course_wishlist_course (course_id)
) ENGINE=InnoDB;

ALTER TABLE course_wishlist
  ADD CONSTRAINT fk_course_wishlist_user
  FOREIGN KEY (user_id) REFERENCES users(id)
  ON DELETE CASCADE
  ON UPDATE RESTRICT;

ALTER TABLE course_wishlist
  ADD CONSTRAINT fk_course_wishlist_course
  FOREIGN KEY (course_id) REFERENCES courses(id)
  ON DELETE CASCADE
  ON UPDATE RESTRICT;