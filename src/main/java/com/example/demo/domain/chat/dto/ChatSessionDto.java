package com.example.demo.domain.chat.dto;

import jakarta.persistence.Column;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatSessionDto {
    private Long userId;

    private Long counselorId;

    private String openKey;

    private String status;

    private String closeReason;

    private String endedBy;

    private LocalDateTime queuedAt;

    private LocalDateTime assignedAt;

    private LocalDateTime startedAt;

    private LocalDateTime endedAt;
}
