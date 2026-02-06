ALTER TABLE coupon
  ADD COLUMN course_id BIGINT NULL;

ALTER TABLE coupon
  ADD INDEX idx_coupon_course (course_id);

ALTER TABLE coupon
  ADD CONSTRAINT fk_coupon_course
    FOREIGN KEY (course_id) REFERENCES courses(id)
    ON DELETE RESTRICT ON UPDATE RESTRICT;

ALTER TABLE coupon_cart
  ADD COLUMN used_at DATETIME NULL;

ALTER TABLE coupon_cart
  ADD COLUMN expired_at DATETIME NULL;