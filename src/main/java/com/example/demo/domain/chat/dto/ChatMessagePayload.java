package com.example.demo.domain.chat.dto;

import com.example.demo.domain.chat.document.ChatMessage;
import com.example.demo.domain.chat.document.ChatMessageAttachment;

import java.time.Instant;
import java.util.List;

public record ChatMessagePayload(
        Long sessionId,          // roomId로 동일하게 넣어도 됨
        String openKey,
        String senderType,       // USER/COUNSELOR
        Long senderUserId,
        String messageType,      // TEXT/FILE
        String content,
        Instant createdAt,
        List<ChatMessage.AttachmentInfo> attachments
) {
    public static ChatMessagePayload systemError(Long roomId, Long myUserId, String msg) {
        return new ChatMessagePayload(
                roomId,
                java.util.UUID.randomUUID().toString(),
                "SYSTEM",
                myUserId,
                "TEXT",
                msg,
                Instant.now(),
                java.util.List.of()
        );
    }
}
