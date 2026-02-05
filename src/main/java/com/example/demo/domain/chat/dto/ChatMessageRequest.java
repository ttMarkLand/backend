package com.example.demo.domain.chat.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class ChatMessageRequest {

    @NotNull
    private Long sessionId;

    @NotBlank
    private String openKey;

    @NotBlank
    private String messageType; // "TEXT", "FILE" 등

    private String content; // 내용은 비어있을 수도 있음 (파일 전송 시 등)
}
