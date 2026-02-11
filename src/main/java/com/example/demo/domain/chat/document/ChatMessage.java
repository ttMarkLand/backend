package com.example.demo.domain.chat.document;

import lombok.*;
import org.springframework.data.annotation.Id; // Mongo용 Id
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Document(collection = "chat_messages")
public class ChatMessage {

    @Id
    private String id;

    @Indexed
    private Long roomId;
    // sessionId = MySQL chat_session.id = roomId 로 사용
    @Indexed
    private Long sessionId;

    @Indexed
    private String openKey;

    private String senderType;   // USER, COUNSELOR, SYSTEM
    private Long senderUserId;   // 보낸 사람 ID (SYSTEM이면 null 가능)
    private String messageType;  // TEXT, FILE 등
    private String content;

    // LocalDateTime 대신 Instant (Mongo의 ISODate랑 궁합이 제일 좋음)
    @Indexed
    private Instant createdAt;

    // ⚠unreadCount는 chat_read_state로 계산할 거라면, 이 필드는 legacy로만 유지
    @Builder.Default
    private List<Long> readUserIds = new ArrayList<>();

    @Builder.Default
    private List<AttachmentInfo> attachments = new ArrayList<>();

    public void addReadUser(Long userId) {
        if (this.readUserIds == null) {
            this.readUserIds = new ArrayList<>();
        }
        if (!this.readUserIds.contains(userId)) {
            this.readUserIds.add(userId);
        }
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AttachmentInfo {
        private String s3Key;
        private String fileName;     // 파일 이름
        private Long fileSize;       // 파일 크기

        // 이미지 판별/다운로드 처리에 필요(추가 권장)
        private String contentType;  // image/png, application/pdf ...
    }
}
