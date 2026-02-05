/* 1. users 테이블에 새로운 통합 컬럼 추가 (일단 NULL 허용으로 생성) */
ALTER TABLE users
    ADD COLUMN email VARCHAR(100),
    ADD COLUMN password VARCHAR(255),
    ADD COLUMN password_updated_at DATETIME,
    ADD COLUMN email_verified_at DATETIME,
    ADD COLUMN provider VARCHAR(20),
    ADD COLUMN provider_user_id VARCHAR(255),
    ADD COLUMN linked_at DATETIME;

/* 2. [데이터 마이그레이션] 기존 user_local_credentials 데이터 옮기기 */
-- 기존 로컬 로그인 정보를 users 테이블로 복사합니다.
UPDATE users u
JOIN user_local_credentials ulc ON u.id = ulc.user_id
SET u.email = ulc.email,
    u.password = ulc.password,
    u.password_updated_at = ulc.updated_at, -- 또는 ulc.created_at
    u.email_verified_at = ulc.updated_at;   -- 인증일이 따로 없다면 수정일 등으로 대체 (필요시 수정)

/* 3. [데이터 마이그레이션] 기존 user_oauth_accounts 데이터 옮기기 */
-- 기존 소셜 로그인 정보를 users 테이블로 복사합니다.
UPDATE users u
JOIN user_oauth_accounts uoa ON u.id = uoa.user_id
SET u.provider = uoa.provider,
    u.provider_user_id = uoa.provider_user_id,
    u.linked_at = uoa.created_at,
    -- 만약 소셜 계정 이메일이 users.email이 비어있을 때 채워야 한다면 아래 주석 해제
    -- u.email = IFNULL(u.email, uoa.email),
    u.password_updated_at = IFNULL(u.password_updated_at, NOW()); -- Null 방지용

/* 4. email 컬럼 제약조건 적용 (NOT NULL 및 UNIQUE) */
-- 주의: 위 마이그레이션 단계에서 email이 채워지지 않은 유저가 있다면 이 단계에서 에러가 발생할 수 있습니다.
-- 기존 데이터가 완벽히 보장되지 않는다면, 아래 NOT NULL 줄은 주석 처리하고 추후 적용하세요.
ALTER TABLE users MODIFY COLUMN email VARCHAR(100) NOT NULL;
ALTER TABLE users ADD CONSTRAINT uq_users_email UNIQUE (email);

/* 5. 불필요해진 구 테이블 삭제 (DROP) */
DROP TABLE IF EXISTS user_local_credentials;
DROP TABLE IF EXISTS user_oauth_accounts;
DROP TABLE IF EXISTS user_auth;