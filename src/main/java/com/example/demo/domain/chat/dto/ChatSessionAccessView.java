package com.example.demo.domain.chat.dto;

import java.time.LocalDateTime;

public record ChatSessionAccessView(
        Long id,
        Long userId,
        Long counselorId,
        String status,
        LocalDateTime startedAt,
        LocalDateTime endedAt
) {
    public boolean isActiveByStartedAt() {
        return startedAt != null && endedAt == null;
    }

    public ChatSessionAccessView(Long id, Long userId, String status, LocalDateTime startedAt, LocalDateTime endedAt) {
        this(id, userId, null, status, startedAt, endedAt);
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Long getCounselorId() { return counselorId; }
    public String getStatus() { return status; }
    public LocalDateTime getStartedAt() { return startedAt; }
    public LocalDateTime getEndedAt() { return endedAt; }
}
