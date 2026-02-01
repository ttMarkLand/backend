package com.example.demo.domain.chat.dto;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatReadStateDto {

    private Long sessionId;

    private Long readerUserId;

    private Long lastReadMessageId;

    private LocalDateTime lastReadAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

}
