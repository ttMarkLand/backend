CREATE TABLE expert_application_teaching_language (
  id BIGINT NOT NULL AUTO_INCREMENT,
  expert_application_id BIGINT NOT NULL,

  -- 프론트 옵션에서 내려오는 코드(예: "EN", "JA" 등) 또는 문자열 키
  language_code VARCHAR(50) NOT NULL,

  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

  PRIMARY KEY (id),

  -- 같은 신청서에 같은 언어가 중복 저장되지 않도록
  UNIQUE KEY uk_expert_app_lang (expert_application_id, language_code)
);

CREATE INDEX idx_expert_app_lang_app
  ON expert_application_teaching_language (expert_application_id);

CREATE INDEX idx_expert_app_lang_code
  ON expert_application_teaching_language (language_code);

ALTER TABLE expert_application_teaching_language
  ADD CONSTRAINT fk_expert_app_lang_app
  FOREIGN KEY (expert_application_id)
  REFERENCES expert_applications (id)
  ON DELETE CASCADE;


CREATE TABLE expert_application_teaching_area (
  id BIGINT NOT NULL AUTO_INCREMENT,
  expert_application_id BIGINT NOT NULL,

  -- 프론트 옵션에서 내려오는 코드(예: "BUSINESS", "EXAM" 등) 또는 문자열 키
  area_code VARCHAR(50) NOT NULL,

  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

  PRIMARY KEY (id),

  -- 같은 신청서에 같은 영역이 중복 저장되지 않도록
  UNIQUE KEY uk_expert_app_area (expert_application_id, area_code)
);

CREATE INDEX idx_expert_app_area_app
  ON expert_application_teaching_area (expert_application_id);

CREATE INDEX idx_expert_app_area_code
  ON expert_application_teaching_area (area_code);

ALTER TABLE expert_application_teaching_area
  ADD CONSTRAINT fk_expert_app_area_app
  FOREIGN KEY (expert_application_id)
  REFERENCES expert_applications (id)
  ON DELETE CASCADE;