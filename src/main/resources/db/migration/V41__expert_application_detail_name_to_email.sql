-- 전문가 신청 기본정보: name 제거, email 추가 (기본정보 [이름, 전화번호] → [이메일, 전화번호])

-- 1) email 컬럼 추가 (기존 행 backfill 후 NOT NULL 적용)
ALTER TABLE `expert_application_detail`
    ADD COLUMN `email` VARCHAR(255) NULL AFTER `phone_number`;

-- 2) 기존 행: expert_applications → users 조인으로 email backfill (없으면 빈 문자열)
UPDATE `expert_application_detail` d
INNER JOIN `expert_applications` a ON a.id = d.expert_application_id
INNER JOIN `users` u ON u.id = a.user_id
SET d.email = COALESCE(TRIM(u.email), '');

-- 3) user 없거나 email이 NULL인 행 방지 (안전용)
UPDATE `expert_application_detail` SET email = '' WHERE email IS NULL;

ALTER TABLE `expert_application_detail`
    MODIFY COLUMN `email` VARCHAR(255) NOT NULL;

-- 4) name 컬럼 제거
ALTER TABLE `expert_application_detail`
    DROP COLUMN `name`;
