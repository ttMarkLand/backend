CREATE TABLE IF NOT EXISTS pending_social_auth (
  id BIGINT NOT NULL AUTO_INCREMENT,
  token_hash CHAR(64) NOT NULL,
  provider VARCHAR(20) NOT NULL,
  provider_user_id VARCHAR(255) NOT NULL,
  provider_email VARCHAR(255) NULL,
  name VARCHAR(100) NULL,
  image_url VARCHAR(1000) NULL,
  expires_at DATETIME NOT NULL,
  used_at DATETIME NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uq_pending_token_hash (token_hash),
  KEY idx_pending_expires_at (expires_at),
  KEY idx_pending_used_at (used_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
