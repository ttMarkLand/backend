-- 1) title 추가 (기존 데이터가 있으니 처음엔 NULL 허용으로 추가)
ALTER TABLE policy
  ADD COLUMN title VARCHAR(40) NULL AFTER id;

-- 2) required 추가 (기본값 false/0, NOT NULL)
ALTER TABLE policy
  ADD COLUMN required TINYINT(1) NOT NULL DEFAULT 0 AFTER locale;

-- 3) 기존 row에 title 채우기
--    가장 안전한 기본은 "title = type" (type이 코드든 한글이든 일단 표시 가능)
UPDATE policy
SET title = COALESCE(NULLIF(title, ''), type)
WHERE title IS NULL OR title = '';

-- 4) title을 NOT NULL로 변경
ALTER TABLE policy
  MODIFY COLUMN title VARCHAR(40) NOT NULL;

DROP INDEX idx_policy_active ON policy;

CREATE INDEX idx_policy_active ON policy(locale, status, effective_at, type);
