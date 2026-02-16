package com.example.demo.domain.chat.dto;

import java.time.Instant;
import java.time.LocalDateTime;

public record ChatRoomEventDto(
        String type,              // "MESSAGE" | "INQUIRY"
        Long roomId,              // = sessionId
        Long userId,              // 학생
        Long counselorId,         // 상담사(없을 수 있음)
        String status,            // "WAITING" | "IN_PROGRESS" | "CLOSED" 등(선택)
        LocalDateTime startedAt,
        LocalDateTime endedAt,

        Integer unreadDelta,      // 목록에서 즉시 +1 하기 위한 delta
        String openKey,           // 중복 방지 키(있으면 좋음)

        String lastMessageType,   // "TEXT" | "IMAGE" | "FILE" 등
        String lastMessagePreview,
        Instant lastMessageAt,
        Long lastSenderUserId,
        String lastSenderType     // "USER" | "COUNSELOR"
) {
    public static ChatRoomEventDto message(
            Long roomId,
            Long userId,
            Long counselorId,
            String status,
            LocalDateTime startedAt,
            LocalDateTime endedAt,
            Integer unreadDelta,
            String openKey,
            String lastMessageType,
            String lastMessagePreview,
            Instant lastMessageAt,
            Long lastSenderUserId,
            String lastSenderType
    ) {
        return new ChatRoomEventDto(
                "MESSAGE",
                roomId,
                userId,
                counselorId,
                status,
                startedAt,
                endedAt,
                unreadDelta,
                openKey,
                lastMessageType,
                lastMessagePreview,
                lastMessageAt,
                lastSenderUserId,
                lastSenderType
        );
    }

    public static ChatRoomEventDto inquiry(
            Long roomId,
            Long userId,
            String status,
            Integer unreadDelta,
            String openKey,
            String lastMessageType,
            String lastMessagePreview,
            Instant lastMessageAt,
            Long lastSenderUserId,
            String lastSenderType
    ) {
        return new ChatRoomEventDto(
                "INQUIRY",
                roomId,
                userId,
                null,
                status,
                null,
                null,
                unreadDelta,
                openKey,
                lastMessageType,
                lastMessagePreview,
                lastMessageAt,
                lastSenderUserId,
                lastSenderType
        );
    }
}
