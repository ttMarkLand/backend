package com.example.demo.domain.chat.dto;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChatReadStateDto {

    private Long sessionId;

    private Long readerUserId;

    private Long lastReadMessageId;

    private LocalDateTime lastReadAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

}
