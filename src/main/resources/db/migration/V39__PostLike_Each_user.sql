
CREATE TABLE post_like (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    post_id BIGINT NOT NULL COMMENT '게시글 ID',
    user_id BIGINT NOT NULL COMMENT '유저 ID',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '추천일시',

    -- 한 유저가 한 게시글에 한 번만 추천할 수 있도록 유니크 제약조건 설정
    CONSTRAINT uk_post_like_post_user UNIQUE (post_id, user_id),

    -- Foreign Key 설정 (게시글이나 유저가 삭제될 때 어떻게 처리할지)
    CONSTRAINT fk_post_like_post FOREIGN KEY (post_id) REFERENCES post(post_id) ON DELETE CASCADE,
    CONSTRAINT fk_post_like_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='게시글 추천 이력';

-- (선택) 유저가 자신이 추천한 글 목록을 빠르게 조회하기 위한 인덱스
CREATE INDEX idx_post_like_user_id ON post_like (user_id);