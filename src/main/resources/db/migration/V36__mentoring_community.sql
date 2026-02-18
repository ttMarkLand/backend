-- =========================================================
-- V36) Mentoring Community (게시글 + 댓글)
-- - 모든 유저(멘토/멘티) 글/댓글 작성 가능
-- - 카테고리: NOTICE | QNA | FREE | REVIEW
-- - 멘토링 상품(mentoring_posts)과 연결 가능(mentoring_post_id)
-- =========================================================

-- 1) 멘토링 커뮤니티 글 테이블
CREATE TABLE mentoring_community_posts (
  id BIGINT NOT NULL AUTO_INCREMENT,

  -- 특정 멘토링(mentoring_posts)과 연결 (전체 커뮤니티면 NULL 허용)
  mentoring_post_id BIGINT NULL,

  -- 작성자
  author_id BIGINT NOT NULL,

  category VARCHAR(20) NOT NULL COMMENT 'NOTICE | QNA | FREE | REVIEW',

  title VARCHAR(200) NOT NULL,
  content LONGTEXT NOT NULL,

  is_pinned TINYINT(1) NOT NULL DEFAULT 0 COMMENT '공지/가이드 고정',
  like_count INT NOT NULL DEFAULT 0,
  comment_count INT NOT NULL DEFAULT 0,

  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  PRIMARY KEY (id),

  -- 목록/검색/정렬용 최소 인덱스
  INDEX idx_mcp_category_created (category, created_at),
  INDEX idx_mcp_mentoring_category_created (mentoring_post_id, category, created_at),
  INDEX idx_mcp_author_created (author_id, created_at),
  INDEX idx_mcp_pinned_created (is_pinned, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- 2) 멘토링 커뮤니티 댓글 테이블
CREATE TABLE mentoring_community_comments (
  id BIGINT NOT NULL AUTO_INCREMENT,

  community_post_id BIGINT NOT NULL,
  author_id BIGINT NOT NULL,

  parent_comment_id BIGINT NULL COMMENT '대댓글(부모 댓글 id)',

  content TEXT NOT NULL,

  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  PRIMARY KEY (id),

  INDEX idx_mcc_post_created (community_post_id, created_at),
  INDEX idx_mcc_author_created (author_id, created_at),
  INDEX idx_mcc_parent (parent_comment_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- =========================================================
-- FK는 마지막에 ALTER로 추가 (v35 스타일)
-- =========================================================

-- mentoring_posts(id)
ALTER TABLE mentoring_community_posts
  ADD CONSTRAINT fk_mcp_mentoring_post
  FOREIGN KEY (mentoring_post_id) REFERENCES mentoring_posts(id);

-- users(id)
ALTER TABLE mentoring_community_posts
  ADD CONSTRAINT fk_mcp_author
  FOREIGN KEY (author_id) REFERENCES users(id);

-- posts(id) : 글 삭제 시 댓글도 삭제되도록 CASCADE (게시판에 자연스러움)
ALTER TABLE mentoring_community_comments
  ADD CONSTRAINT fk_mcc_post
  FOREIGN KEY (community_post_id) REFERENCES mentoring_community_posts(id)
  ON DELETE CASCADE;

-- users(id)
ALTER TABLE mentoring_community_comments
  ADD CONSTRAINT fk_mcc_author
  FOREIGN KEY (author_id) REFERENCES users(id);

-- self FK (대댓글)
ALTER TABLE mentoring_community_comments
  ADD CONSTRAINT fk_mcc_parent
  FOREIGN KEY (parent_comment_id) REFERENCES mentoring_community_comments(id);
