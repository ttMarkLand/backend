package com.example.demo.domain.chat.dto;

import jakarta.persistence.Column;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;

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

    private ZonedDateTime queuedAt;

    private LocalDateTime assignedAt;

    private LocalDateTime startedAt;

    private LocalDateTime endedAt;
}
