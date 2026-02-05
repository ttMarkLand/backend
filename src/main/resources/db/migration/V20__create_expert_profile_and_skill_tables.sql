-- 운영용 전문가 프로필/스킬 테이블

CREATE TABLE experts (
  id BIGINT NOT NULL AUTO_INCREMENT,

  user_id BIGINT NOT NULL,

  -- 운영 상태 (필요 최소만)
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

  -- 어떤 신청서로 승인되었는지 추적(감사/원천)
  approved_application_id BIGINT NULL,

  -- 승인/동기화 수행 관리자(선택)
  approved_by_admin_id BIGINT NULL,

  approved_at DATETIME NULL,

  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  PRIMARY KEY (id),

  UNIQUE KEY uk_experts_user (user_id)
);

CREATE INDEX idx_experts_status ON experts (status);

ALTER TABLE experts
  ADD CONSTRAINT fk_experts_approved_application
  FOREIGN KEY (approved_application_id) REFERENCES expert_applications (id)
  ON DELETE SET NULL;


-- 전문가 언어 스킬
CREATE TABLE expert_teaching_language (
  id BIGINT NOT NULL AUTO_INCREMENT,

  expert_id BIGINT NOT NULL,
  language_code VARCHAR(50) NOT NULL,

  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

  PRIMARY KEY (id),

  UNIQUE KEY uk_expert_lang (expert_id, language_code)
);

CREATE INDEX idx_expert_lang_expert
  ON expert_teaching_language (expert_id);

CREATE INDEX idx_expert_lang_code
  ON expert_teaching_language (language_code);

ALTER TABLE expert_teaching_language
  ADD CONSTRAINT fk_expert_lang_expert
  FOREIGN KEY (expert_id) REFERENCES experts (id)
  ON DELETE CASCADE;


-- 전문가 영역 스킬
CREATE TABLE expert_teaching_area (
  id BIGINT NOT NULL AUTO_INCREMENT,

  expert_id BIGINT NOT NULL,
  area_code VARCHAR(50) NOT NULL,

  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

  PRIMARY KEY (id),

  UNIQUE KEY uk_expert_area (expert_id, area_code)
);

CREATE INDEX idx_expert_area_expert
  ON expert_teaching_area (expert_id);

CREATE INDEX idx_expert_area_code
  ON expert_teaching_area (area_code);

ALTER TABLE expert_teaching_area
  ADD CONSTRAINT fk_expert_area_expert
  FOREIGN KEY (expert_id) REFERENCES experts (id)
  ON DELETE CASCADE;