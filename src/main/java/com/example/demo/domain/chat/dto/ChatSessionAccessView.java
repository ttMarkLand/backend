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
}
