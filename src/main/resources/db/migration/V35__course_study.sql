-- 1) courses에 "총 회차 수" 컬럼 추가 (커리큘럼 고정 전제)
ALTER TABLE courses
  ADD COLUMN total_units_count INT NOT NULL DEFAULT 0
  COMMENT '공개(고정) 커리큘럼 기준 회차(유닛) 총 개수';

-- 2) 회차(유닛) 단위 학습 진도 테이블
--    ※ course_unit_id 는 "회차 PK" 컬럼명으로 쓸 거고,
--       실제 회차 테이블/컬럼명은 너희 커리큘럼 테이블에 맞춰 매핑하면 됨.
CREATE TABLE user_course_unit_progress (
  id BIGINT NOT NULL AUTO_INCREMENT,

  -- FK 컬럼(쓰기용) : FK 제약은 아래 ALTER에서 일괄 추가
  user_id BIGINT NOT NULL,
  course_id BIGINT NOT NULL,
  course_unit_id BIGINT NOT NULL,

  -- 영상 메타 (진도율 분모/청크 계산에 필요)
  duration_sec INT NOT NULL COMMENT '영상 길이(초)',
  chunk_size_sec SMALLINT NOT NULL DEFAULT 10 COMMENT '청크 크기(초)',

  -- 청크(coverage) 저장: NULL이면 "아직 아무 청크도 없음"으로 해석
  watched_chunks BLOB NULL COMMENT '청크 비트맵(바이너리)',
  watched_chunk_count INT NOT NULL DEFAULT 0 COMMENT '시청 완료 청크 개수(중복 제외)',

  -- 이어보기/표시용
  last_position_sec INT NOT NULL DEFAULT 0 COMMENT '마지막 시청 위치(초)',
  last_accessed_at DATETIME NULL COMMENT '마지막 시청 시간',

  -- 완료 체크(90% 이상 등) 캐시
  is_completed TINYINT(1) NOT NULL DEFAULT 0 COMMENT '회차 완료 여부',
  completed_at DATETIME NULL COMMENT '회차 완료 시간',

  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  PRIMARY KEY (id),

  -- UPSERT 기준 유니크
  CONSTRAINT uk_user_course_unit_progress_user_unit UNIQUE (user_id, course_unit_id),

  -- 조회/집계용 인덱스 (MVP 기준 최소)
  INDEX idx_user_course_unit_progress_user_course (user_id, course_id),
  INDEX idx_user_course_unit_progress_user_course_completed (user_id, course_id, is_completed),

  -- FK 추가 대비(인덱스 없으면 MySQL이 자동 생성하면서 이름이 지저분해질 수 있음)
  INDEX idx_user_course_unit_progress_course (course_id),
  INDEX idx_user_course_unit_progress_course_unit (course_unit_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- users(id)
ALTER TABLE user_course_unit_progress
  ADD CONSTRAINT fk_user_course_unit_progress_user
  FOREIGN KEY (user_id) REFERENCES users(id);

-- courses(id)
ALTER TABLE user_course_unit_progress
  ADD CONSTRAINT fk_user_course_unit_progress_course
  FOREIGN KEY (course_id) REFERENCES courses(id);

ALTER TABLE user_course_unit_progress
  ADD CONSTRAINT fk_user_course_unit_progress_course_unit
  FOREIGN KEY (course_unit_id) REFERENCES courses_curriculum(id);

ALTER TABLE course_att
  ADD COLUMN duration_sec INT NULL;

ALTER TABLE upload_staging_files
  ADD COLUMN duration_sec INT NULL;
