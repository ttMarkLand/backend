-- 공휴일 자동등록 테이블 추가
CREATE TABLE IF NOT EXISTS `kr_holiday` (
  `holiday_date` DATE NOT NULL,
  `name` VARCHAR(200) NOT NULL COLLATE 'utf8mb4_0900_ai_ci',
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`holiday_date`) USING BTREE
)
COLLATE='utf8mb4_0900_ai_ci'
ENGINE=InnoDB;

-- support_closure테이블에 공휴일 등록이 자동인지 수동인지 구분하는 컬럼 추가
ALTER TABLE `support_closure`
  ADD COLUMN `source` ENUM('AUTO','MANUAL') NOT NULL DEFAULT 'MANUAL' AFTER `reason`;

ALTER TABLE `support_closure`
  ADD INDEX `idx_support_closure_source` (`source`, `start_at`, `end_at`);

-- 공휴일 중복 방지 유니크
ALTER TABLE `support_closure`
  ADD CONSTRAINT `uk_support_closure_source_range` UNIQUE (`source`, `start_at`, `end_at`);