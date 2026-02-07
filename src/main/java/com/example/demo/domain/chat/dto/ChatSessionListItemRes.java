package com.example.demo.domain.chat.dto;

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
) {}
