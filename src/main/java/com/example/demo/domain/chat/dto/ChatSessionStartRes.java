package com.example.demo.domain.chat.dto;

import java.time.LocalDateTime;

public record ChatSessionStartRes(
        Long roomId,
        String status,
        LocalDateTime queuedAt,
        LocalDateTime startedAt,
        Long userId,
        Long counselorId
) {}
