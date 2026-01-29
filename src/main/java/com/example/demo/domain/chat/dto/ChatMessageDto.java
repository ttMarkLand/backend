package com.example.demo.domain.chat.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageDto {
    private Long id;              // 상속받은 ID를 담기 위해 필수
    private Long sessionId;       // 엔터티의 sessionId와 이름 일치
    private String senderType;    // 엔터티와 이름 일치
    private Long senderUserId;    // 엔터티와 이름 일치
    private String messageType;   // 엔터티와 이름 일치
    private String content;       // 엔터티와 이름 일치
    private LocalDateTime createdAt;
}
