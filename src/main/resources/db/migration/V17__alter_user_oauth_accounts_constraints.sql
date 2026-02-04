-- 1) 기존 NULL 데이터 정리 (혹시 과거 데이터가 NULL로 들어가 있으면 ALTER에서 터질 수 있음)
UPDATE user_oauth_accounts
SET provider_email_verified = 0
WHERE provider_email_verified IS NULL;

UPDATE user_oauth_accounts
SET linked_at = CURRENT_TIMESTAMP
WHERE linked_at IS NULL;


-- 2) provider_email 길이 확장 (선택이지만 추천)
ALTER TABLE user_oauth_accounts
  MODIFY COLUMN provider_email VARCHAR(255) NULL;


-- 3) 기본값(DB 레벨) 지정 (선택이지만 추천)
ALTER TABLE user_oauth_accounts
  MODIFY COLUMN provider_email_verified TINYINT(1) NOT NULL DEFAULT 0,
  MODIFY COLUMN linked_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP;


-- 4) 한 User에 같은 provider 중복 연결 방지 유니크 추가 (추천)
---- 이미 동일 provider가 user_id에 여러개 붙어있는 데이터가 있으면 이 단계에서 실패함.
--ALTER TABLE user_oauth_accounts
--  ADD CONSTRAINT uq_oauth_user_provider UNIQUE (user_id, provider);
