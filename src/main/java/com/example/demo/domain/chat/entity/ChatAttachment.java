package com.example.demo.domain.chat.entity;

import com.example.demo.base.enums.NodeType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.springframework.data.annotation.CreatedDate;

import java.time.LocalDateTime;

@Entity
@Table(name = "chat_attachments")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ChatAttachment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "message_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE) // DB의 ON DELETE CASCADE와 동기화
    private ChatMessage message;

    @Column(name = "s3_url", nullable = false, columnDefinition = "TEXT")
    private String s3Url;

    @Column(name = "file_name", length = 255)
    private String fileName;

    @Column(name = "file_size")
    private Long fileSize;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime createdAt;

    @Builder
    public ChatAttachment(ChatMessage message, String s3Url, String fileName, Long fileSize) {
        this.message = message;
        this.s3Url = s3Url;
        this.fileName = fileName;
        this.fileSize = fileSize;
    }
}
    /*  [DDL]
CREATE TABLE chat_flows (
	id BIGINT AUTO_INCREMENT PRIMARY KEY,
	parent_id BIGINT NULL,                 -- 상위 노드 ID (NULL이면 최상위 루트 메뉴)
	node_type VARCHAR(20) NOT NULL,        -- 노드 타입 (MENU, ANSWER, ACTION 등)
	button_text VARCHAR(100) NOT NULL,     -- 사용자가 누를 버튼의 텍스트
	response_message TEXT,                 -- 버튼 클릭 시 봇이 출력할 멘트
	action_code VARCHAR(50) NULL,          -- 앱 기능 연동용 코드 (예: OPEN_PAGE_A)
	display_order INT DEFAULT 0,           -- 버튼 노출 순서
	is_active BOOLEAN DEFAULT TRUE,        -- 노출 여부

	FOREIGN KEY (parent_id) REFERENCES chat_flows(id) ON DELETE CASCADE,
	INDEX idx_parent_id (parent_id)        -- 조회 성능을 위한 필수 인덱스
);
*/

