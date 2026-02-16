-- V20260215__order_items_unify_course_mentoring__no_dup_indexes.sql
-- 기준: Flyway V1 baseline에 존재하는 인덱스/키는 중복 생성하지 않음

SET FOREIGN_KEY_CHECKS = 0;

-- =========================================================
-- 0) 기존 FK 제거 (course_order_items 테이블을 없앨 것이므로 선행 필수)
-- =========================================================
-- user_entitlement_access -> course_order_items
ALTER TABLE `user_entitlement_access`
  DROP FOREIGN KEY `fk_user_entitlement_access_course_order_item`;

-- user_entitlements -> course_order_items
ALTER TABLE `user_entitlements`
  DROP FOREIGN KEY `fk_user_entitlements_course_order_item`;

-- mentoring_order_items / course_order_items 자체 FK는 테이블 DROP로 함께 정리됨
-- (FK_CHECKS=0 상태이므로 DROP 가능)

-- =========================================================
-- 1) 기존 아이템 테이블 삭제
-- =========================================================
DROP TABLE IF EXISTS `mentoring_order_items`;
DROP TABLE IF EXISTS `course_order_items`;

-- =========================================================
-- 2) orders 확장 (PENDING 재사용/확장 대비)
--    ※ baseline의 orders에는 idx_orders_user_id, idx_orders_coupon_id가 이미 있음
--       -> 중복 생성 안 함
-- =========================================================
ALTER TABLE `orders`
  ADD COLUMN `order_type` VARCHAR(20) NOT NULL DEFAULT 'COURSE' AFTER `status`,
  ADD COLUMN `scope_key`  VARCHAR(100) NULL AFTER `order_type`,
  ADD COLUMN `expires_at` DATETIME NULL AFTER `ordered_at`,
  ADD COLUMN `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
    ON UPDATE CURRENT_TIMESTAMP AFTER `expires_at`;

-- 신규 인덱스( baseline에 없음 )
CREATE INDEX `idx_orders_status_ordered_at`
  ON `orders` (`status`, `ordered_at`);

CREATE INDEX `idx_orders_pending_scope`
  ON `orders` (`user_id`, `order_type`, `scope_key`, `status`);

-- =========================================================
-- 3) 새 테이블: order_items (강의/멘토링 2 FK 컬럼 방식)
-- =========================================================
CREATE TABLE `order_items` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `order_id` BIGINT NOT NULL,

  `course_id` BIGINT NULL,
  `mentoring_post_id` BIGINT NULL,

  `qty` INT NOT NULL DEFAULT 1,
  `unit_price` BIGINT NOT NULL,
  `line_amount` BIGINT NOT NULL,

  PRIMARY KEY (`id`),

  -- 같은 주문에서 같은 강의 중복 방지(강의 행들만)
  CONSTRAINT `uk_order_items_order_course` UNIQUE (`order_id`, `course_id`),

  -- 같은 주문에서 같은 멘토링글 중복 방지(멘토링 행들만)
  CONSTRAINT `uk_order_items_order_mentoring_post` UNIQUE (`order_id`, `mentoring_post_id`),

  -- 정확히 하나만 채우기: (course_id != null) XOR (mentoring_post_id != null)
  CONSTRAINT `ck_order_items_exactly_one_ref` CHECK (
    (`course_id` IS NOT NULL AND `mentoring_post_id` IS NULL)
    OR
    (`course_id` IS NULL AND `mentoring_post_id` IS NOT NULL)
  )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- order_items 인덱스( baseline에 없고, 단일 조회 최적화 목적 )
-- ※ order_id 단독 인덱스는 uk_* 인덱스(두 개)로 커버되어 중복 가능성이 커서 생략
CREATE INDEX `idx_order_items_course_id`
  ON `order_items` (`course_id`);

CREATE INDEX `idx_order_items_mentoring_post_id`
  ON `order_items` (`mentoring_post_id`);

-- =========================================================
-- 4) user_entitlement_access: course_order_item_id -> order_item_id
--    ※ baseline에 uk_user_entitlement_access_order_item(unique), idx_user_entitlement_access_user_id가 이미 있음
--       -> 중복 생성 안 함
-- =========================================================
ALTER TABLE `user_entitlement_access`
  CHANGE COLUMN `course_order_item_id` `order_item_id` BIGINT NOT NULL;

-- =========================================================
-- 5) user_entitlements: course_order_item_id -> order_item_id
--    ※ baseline에 idx_user_entitlements_course_order_item_id가 이미 있고,
--       컬럼 rename 시 인덱스도 자동으로 새 컬럼을 가리키게 됨(이름은 그대로 남음)
--       -> 인덱스 재생성 안 함
-- =========================================================
ALTER TABLE `user_entitlements`
  CHANGE COLUMN `course_order_item_id` `order_item_id` BIGINT NOT NULL;

-- (권장) 주문아이템 1건당 히스토리 1회만
-- baseline에는 해당 UNIQUE가 없으므로 신규 추가(중복이 있으면 실패)
ALTER TABLE `user_entitlements`
  ADD CONSTRAINT `uk_user_entitlements_order_item` UNIQUE (`order_item_id`);

-- =========================================================
-- 6) 새 FK 추가 (baseline처럼 ALTER로 추가)
-- =========================================================
ALTER TABLE `order_items`
  ADD CONSTRAINT `fk_order_items_order`
  FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`);

ALTER TABLE `order_items`
  ADD CONSTRAINT `fk_order_items_course`
  FOREIGN KEY (`course_id`) REFERENCES `courses` (`id`);

ALTER TABLE `order_items`
  ADD CONSTRAINT `fk_order_items_mentoring_post`
  FOREIGN KEY (`mentoring_post_id`) REFERENCES `mentoring_posts` (`id`);

-- user_entitlement_access: 기존은 ON DELETE CASCADE였음(유지)
ALTER TABLE `user_entitlement_access`
  ADD CONSTRAINT `fk_user_entitlement_access_order_item`
  FOREIGN KEY (`order_item_id`) REFERENCES `order_items` (`id`)
  ON DELETE CASCADE;

-- user_entitlements: 기존은 CASCADE 없었음(유지 = RESTRICT)
ALTER TABLE `user_entitlements`
  ADD CONSTRAINT `fk_user_entitlements_order_item`
  FOREIGN KEY (`order_item_id`) REFERENCES `order_items` (`id`);

SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE course_cart_items (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  course_id BIGINT NOT NULL,
  qty INT NOT NULL DEFAULT 1,

  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  PRIMARY KEY (id),

  -- 중복 담기 방지(유저당 강의 1개만)
  UNIQUE KEY uk_course_cart_items_user_course (user_id, course_id),

  -- 조회 성능용 인덱스
  KEY idx_course_cart_items_user (user_id),
  KEY idx_course_cart_items_course (course_id),
  KEY idx_course_cart_items_user_created (user_id, created_at),

  -- qty=1 강제(※ MySQL 버전에 따라 CHECK 미적용일 수 있음)
  CONSTRAINT ck_course_cart_items_qty CHECK (qty = 1)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;

  ALTER TABLE course_cart_items
    ADD CONSTRAINT fk_course_cart_items_user
    FOREIGN KEY (user_id) REFERENCES users(id);

  ALTER TABLE course_cart_items
    ADD CONSTRAINT fk_course_cart_items_course
    FOREIGN KEY (course_id) REFERENCES courses(id);