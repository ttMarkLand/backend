CREATE TABLE chat_attachments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    -- 기존 chat_user_inputs.id 대신 유저의 chat_message.id를 참조하도록 수정
    message_id BIGINT NOT NULL COMMENT 'chat_message 테이블의 ID 참조',

    s3_url TEXT NOT NULL COMMENT 'S3 또는 LocalStack 파일 경로',
    file_name VARCHAR(255) COMMENT '원본 파일명',
    file_size BIGINT COMMENT '파일 용량(bytes)',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    -- [핵심] FK 설정: chat_message 삭제 시 해당 메시지의 첨부파일 정보도 자동 삭제
    CONSTRAINT fk_attachments_message_id FOREIGN KEY (message_id)
        REFERENCES chat_message (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;