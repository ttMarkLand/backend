ALTER TABLE coupon
  ADD COLUMN start_date DATETIME NOT NULL;

ALTER TABLE coupon
  ADD COLUMN create_by BIGINT NOT NULL;

ALTER TABLE coupon
  ADD INDEX idx_coupon_create_by (create_by);

ALTER TABLE coupon
  ADD CONSTRAINT fk_coupon_create_by
    FOREIGN KEY (create_by) REFERENCES users(id)
    ON DELETE RESTRICT ON UPDATE RESTRICT;

ALTER TABLE `order`
  MODIFY COLUMN `order_code` VARCHAR(64) NOT NULL;