-- V14__create_expert_application_att.sql

CREATE TABLE expert_application_att (
  id BIGINT NOT NULL AUTO_INCREMENT,
  expert_application_id BIGINT NOT NULL,

  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

  file_size_bytes BIGINT NOT NULL,
  checksum VARCHAR(64) NOT NULL,

  s3_key VARCHAR(1024) NOT NULL,
  content_type VARCHAR(255) NOT NULL,
  original_file_name VARCHAR(255) NOT NULL,
  storage_provider VARCHAR(20) NOT NULL,

  PRIMARY KEY (id)
);

CREATE INDEX idx_expert_application_att_expert_application
  ON expert_application_att (expert_application_id);

ALTER TABLE expert_application_att
  ADD CONSTRAINT fk_expert_application_att_expert_application
  FOREIGN KEY (expert_application_id) REFERENCES expert_applications (id);
