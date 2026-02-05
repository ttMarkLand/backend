package com.example.demo.domain.chat.document;

import jakarta.persistence.Id;
import lombok.*;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Document(collection = "chat_messages") // MongoDB 컬렉션 이름
public class ChatMessage {
    @Id
    private String id; // MongoDB 전용 String ID (ObjectId)

    private Long sessionId; // MySQL의 상담세션 고유 ID (연결고리)
    private String openKey; // 클라이언트 중복 방지 키
    private String senderType; // USER, COUNSELOR, SYSTEM
    private Long senderUserId; // 보낸 사람 ID
    private String messageType; // TEXT, FILE 등
    private String content; // 메시지 본문
    private LocalDateTime createdAt; // 생성 시간

    // [읽음 상태 관리] 읽은 유저들의 ID 리스트.
    // 기본적으로 보낸 사람의 ID를 담고 시작, 배열의 길이를 통해 읽음 상태를 프론트에서 판단함.
    // 예: [보낸사람] / length = 1 -> [보낸사람,받은사람] / length = 2
    @Builder.Default
    private List<Long> readUserIds = new ArrayList<>();

    // [첨부파일 관리]
    @Builder.Default
    private List<AttachmentInfo> attachments = new ArrayList<>();

    // 읽은 유저 추가 메서드
    public void addReadUser(Long userId) {
        if(this.readUserIds == null){
          this.readUserIds = new ArrayList<>();
        } if (!readUserIds.contains(userId)) {
            this.readUserIds.add(userId);
        }
    }

    // 첨부파일 정보 내부 클래스(ChatAttachment 엔티티 대체)
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AttachmentInfo {
        private String s3Url;    // S3 경로
        private String fileName; // 파일 이름
        private Long fileSize;   // 파일 크기
    }
}
