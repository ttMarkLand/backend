package com.example.demo.domain.chat.dto;

import com.example.demo.domain.chat.entity.ChatSession;

import java.time.LocalDateTime;

public record ChatSessionListItemRes(
        Long roomId,
        Long userId,
        Long counselorId,
        String status,
        LocalDateTime queuedAt,
        LocalDateTime assignedAt,
        LocalDateTime startedAt,
        LocalDateTime endedAt,
        long unreadCount
) {
    // unreadCount를 외부에서 계산해서 넣는 버전
    public static ChatSessionListItemRes from(ChatSession s, long unreadCount) {
        if (s == null) return null;

        return new ChatSessionListItemRes(
                s.getId(),
                s.getUserId(),
                s.getCounselorId(),
                s.getStatus(),
                s.getQueuedAt(),
                s.getAssignedAt(),
                s.getStartedAt(),
                s.getEndedAt(),
                unreadCount
        );
    }

    // unreadCount 계산이 아직 없거나 0으로 내려줄 때 쓰는 버전
    public static ChatSessionListItemRes from(ChatSession s) {
        return from(s, 0L);
    }
}
