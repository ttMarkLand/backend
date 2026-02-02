-- 1. 컬럼 추가
-- status: Enum 처리를 위해 VARCHAR로 지정, 기존 데이터는 모두 'PENDING'(대기)으로 초기화
-- admin_id: 승인자 ID (NULL 허용)
-- reject_reason: 반려 사유 (NULL 허용)
ALTER TABLE counselor_absence
    ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'PENDING' AFTER reason,
    ADD COLUMN admin_id BIGINT NULL AFTER status,
    ADD COLUMN reject_reason VARCHAR(255) NULL AFTER admin_id;

-- 2. 외래키(FK) 설정
-- admin_id가 users 테이블의 id를 참조하도록 설정 (승인자 = 관리자도 User 테이블에 있다고 가정)
-- 제약조건 이름(fk_absence_admin)은 관리하기 편한 이름으로 설정
ALTER TABLE counselor_absence
    ADD CONSTRAINT fk_absence_admin
    FOREIGN KEY (admin_id) REFERENCES users (id);

-- 3. 인덱스 업데이트 (선택 사항)
-- 엔티티에서 @Index 이름과 컬럼 구성이 변경되었으므로, 기존 인덱스를 삭제하고 새로 만듭니다.
-- (기존 인덱스 이름: idx_absence_counselor_range)
-- 만약 기존 인덱스 이름이 다르다면 그 이름에 맞춰 DROP 해주세요.
DROP INDEX idx_absence_counselor_range ON counselor_absence;

CREATE INDEX idx_absence_counselor_status
    ON counselor_absence (counselor_id, status, start_at, end_at);