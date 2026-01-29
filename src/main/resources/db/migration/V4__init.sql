CREATE TABLE auth_session (
  id               BIGINT NOT NULL AUTO_INCREMENT,
  user_id          BIGINT NOT NULL,
  refresh_hash     VARCHAR(64) NOT NULL,
  expires_at       DATETIME(6) NOT NULL,
  revoked_at       DATETIME(6) NULL,
  replaced_by_hash VARCHAR(64) NULL,
  created_at       DATETIME(6) NOT NULL,
  last_used_at     DATETIME(6) NULL,

  PRIMARY KEY (id),
  UNIQUE KEY uq_auth_session_refresh_hash (refresh_hash),
  KEY idx_auth_session_user_id (user_id),
  KEY idx_auth_session_expires_at (expires_at),

  CONSTRAINT fk_auth_session_user
    FOREIGN KEY (user_id) REFERENCES users(id)
    ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE user_auth (
  user_id             BIGINT NOT NULL,
  login_id            VARCHAR(64) NULL,
  password_hash       VARCHAR(255) NULL,
  password_changed_at DATETIME(6) NULL,
  created_at          DATETIME(6) NOT NULL,
  updated_at          DATETIME(6) NOT NULL,
  PRIMARY KEY (user_id),
  UNIQUE KEY uq_user_auth_login_id (login_id),
  CONSTRAINT fk_user_auth_user
    FOREIGN KEY (user_id) REFERENCES users(id)
    ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


