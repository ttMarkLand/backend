-- 1) 컬럼 추가 (기존 데이터가 있으니 NULL 허용으로 먼저 추가하는 게 안전)
ALTER TABLE board
  ADD COLUMN module_code VARCHAR(30) NULL AFTER board_name;

-- 2) 기존 데이터 백필: 기존 보드들은 일단 COMMUNITY로(원하면 LEGACY 등으로)
UPDATE board
   SET module_code = 'COMMUNITY'
 WHERE module_code IS NULL;

-- 3) NOT NULL + DEFAULT 확정
ALTER TABLE board
  MODIFY module_code VARCHAR(30) NOT NULL DEFAULT 'COMMUNITY';

-- 4) 조회 최적화 인덱스(모듈별 활성보드 목록)
CREATE INDEX ix_board_module_active
  ON board (module_code, is_active);
