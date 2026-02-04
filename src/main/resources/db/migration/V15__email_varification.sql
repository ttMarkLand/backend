CREATE TABLE `email_verification` (
    `id` BigInt NOT NULL AUTO_INCREMENT,
    `email` VARCHAR(100) NOT NULL COMMENT '인증 요청 이메일',
    `code` CHAR(6) NOT NULL COMMENT '6자리 인증번호',
    `expired_at` DATETIME NOT NULL COMMENT '만료 시간',
    `is_verified` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '인증 여부 (0:미완료, 1:완료)',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '생성 일시',
    PRIMARY KEY (`id`),
    -- 검색 성능 향상을 위한 인덱스 추가 [cite: 2026-02-03]
    INDEX `idx_email_code` (`email`, `code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE EVENT IF NOT EXISTS `clean_expired_verification`
ON SCHEDULE EVERY 1 HOUR -- 주기 설정 (1시간마다) [cite: 2026-02-03]
STARTS CURRENT_TIMESTAMP -- 시작 시간 설정 [cite: 2026-02-03]
DO
  DELETE FROM `email_verification`
  WHERE `expired_at` < NOW() - INTERVAL 1 HOUR; -- 1시간 지난 데이터 삭제 [cite: 2026-02-03]