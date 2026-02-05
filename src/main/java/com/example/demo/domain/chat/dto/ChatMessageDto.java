package com.example.demo.domain.chat.dto;

import com.example.demo.domain.chat.Enum.MessageType;
import com.example.demo.domain.chat.Enum.SenderType;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatMessageDto {

    // 1. 세션 및 식별 정보
    private Long sessionId;        // DDL: session_id (FK)
    private String openKey;        // chat_session 테이블의 UUID (프론트에서 식별용으로 자주 사용)

    // 2. 발신자 정보
    private SenderType senderType; // DDL: sender_type (USER/COUNSELOR/SYSTEM)
    private Long senderUserId;     // DDL: sender_user_id (SYSTEM일 경우 null)

    // 3. 메시지 본문
    private MessageType messageType; // DDL: message_type (기본값 'TEXT')
    private String content;          // DDL: content

    // 4. 시간 기록
    private LocalDateTime createdAt; // DDL: created_at (전송 시점 기록)

    /**
     * 시스템 메시지 생성을 위한 정적 팩토리 메서드 예시
     */
    public static ChatMessageDto createSystemMessage(Long sessionId, String content) {
        return ChatMessageDto.builder()
                .sessionId(sessionId)
                .senderType(SenderType.SYSTEM)
                .senderUserId(null) // SYSTEM은 ID가 없음
                .messageType(MessageType.TEXT)
                .content(content)
                .createdAt(LocalDateTime.now())
                .build();
    }
}
