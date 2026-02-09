package com.example.demo.domain.chat.dto;

import com.example.demo.domain.chat.Enum.MessageType;
import com.example.demo.domain.chat.Enum.SenderType;
import com.example.demo.domain.chat.document.ChatMessage;
import lombok.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatMessageDto {

    // 1. 세션 및 식별 정보
    private String id;             // MongoDB Document ID (React key용)
    private Long sessionId;        // 상담 세션 ID
    private String openKey;        // 클라이언트 고유키

    // 2. 발신자 정보
    private String senderType;     // "USER", "COUNSELOR", "SYSTEM" (TS 타입 호환)
    private Long senderUserId;     // 보낸 사람 ID

    // 3. 메시지 본문 및 타입
    private String messageType;    // "TEXT", "FILE", "IMAGE"
    private String content;        // 내용

    // 응답에만 필요한 부가 정보
    private int unreadCount;                 // 읽지 않은 사람 수 (계산된 필드)
    private List<Long> readUserIds;           // 읽은 사람 ID 목록 (1, 0 표시용)
    private List<AttachmentDto> attachments;  // 첨부파일 목록 (이미지/파일 렌더링용)

    // 5. 시간 기록
    private Instant createdAt;

    /**
     * [내부 클래스] 첨부파일 DTO
     * ChatMessage Document 내부의 AttachmentInfo와 매핑됨
     */
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AttachmentDto {
        private String s3Key;
        private String fileName;
        private Long fileSize;

        public static AttachmentDto from(ChatMessage.AttachmentInfo info) {
            return AttachmentDto.builder()
                    .s3Key(info.getS3Key())
                    .fileName(info.getFileName())
                    .fileSize(info.getFileSize())
                    .build();
        }
    }

    // 엔티티(DB값) -> ResponseDto 변환 메서드
    public static ChatMessageDto from(ChatMessage doc) {
        return ChatMessageDto.builder()
                .id(doc.getId())
                .sessionId(doc.getSessionId())
                .openKey(doc.getOpenKey())
                .senderType(doc.getSenderType())
                .senderUserId(doc.getSenderUserId())
                .messageType(doc.getMessageType())
                .content(doc.getContent())
                .createdAt(doc.getCreatedAt())

                // 읽음 안읽음 처리를 위한 로직(2명 - 읽은사람 수 = 안읽은 사람 수)
                // 프론트에 1(안읽음)을 띄울지 말지 결정하는 값 계산
                // 1:1 채팅 기준 = readUserIds에 2명이 있으면 0, 1명이면 1
                .unreadCount(doc.getReadUserIds() == null ? 1 : Math.max(0, 2 - doc.getReadUserIds().size()))

                // 첨부파일이 없으면 빈배열 반환, 있으면
                .attachments(doc.getAttachments() == null ? Collections.emptyList() :
                        doc.getAttachments().stream() // .stream = 리스트 하나씩 내보냄
                                .map(AttachmentDto::from) // 몽고DB 내부객체(AttachmentInfo)를 프론트용 객체(AttachmentDto)로 변환
                                .collect(Collectors.toList())) // 변환한걸 리스트로 다시 포장
                .build();
    }
}
