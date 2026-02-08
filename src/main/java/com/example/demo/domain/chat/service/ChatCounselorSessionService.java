package com.example.demo.domain.chat.service;

import com.example.demo.domain.chat.dto.ChatMessagePayload;
import com.example.demo.domain.chat.dto.ChatSessionListItemRes;
import com.example.demo.domain.chat.entity.ChatSession;
import com.example.demo.domain.chat.repository.ChatSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatCounselorSessionService {

    private static final ZoneId KST = ZoneId.of("Asia/Seoul");

    private final ChatSessionRepository chatSessionRepository;
    private final ChatUnreadCountService chatUnreadCountService; // B안(몽고 read_state 기반)
    private final ChatReadStateService chatReadStateService;
    private final SimpMessagingTemplate messagingTemplate;

    @Transactional(readOnly = true)
    public List<ChatSessionListItemRes> getInbox(Long counselorId) {
        List<ChatSession> list = chatSessionRepository.findCounselorInbox(counselorId);
        return list.stream().map(s -> toResWithUnread(s, counselorId)).toList();
    }

    @Transactional
    public ChatSessionListItemRes accept(Long roomId, Long counselorId) {
        ChatSession s = chatSessionRepository.findById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("채팅방이 존재하지 않습니다. roomId=" + roomId));

        // 이미 다른 상담사가 선점했으면 막음
        if (s.getCounselorId() != null && !s.getCounselorId().equals(counselorId)) {
            throw new IllegalStateException("이미 다른 상담사가 배정된 방입니다. roomId=" + roomId);
        }

        // 배정 처리
        if (s.getCounselorId() == null) {
            s.setCounselorId(counselorId);
            s.setAssignedAt(LocalDateTime.now(KST));
        }

        // 시작 처리 (너가 말한 “status String이라 startedAt 기준”)
        if (s.getStartedAt() == null) {
            s.setStartedAt(LocalDateTime.now(KST));
        }
        s.setStatus("ACTIVE");

        ChatSession saved = chatSessionRepository.save(s);

        // ✅ 학생에게 “수락됨” 알림 (replies 채널로)
        // (프론트: /user/queue/reply에서 이걸 받고 activeRoomId 세팅)
        Long studentUserId = saved.getUserId();

        ChatMessagePayload acceptedNotice = new ChatMessagePayload(
                saved.getId(),
                java.util.UUID.randomUUID().toString(),
                "SYSTEM",
                counselorId,
                "TEXT",
                "상담사가 상담을 수락했습니다. 이제 메시지를 보낼 수 있습니다.",
                java.time.Instant.now(),
                java.util.List.of()
        );

        messagingTemplate.convertAndSendToUser(
                String.valueOf(studentUserId),
                "/queue/reply",
                acceptedNotice
        );

        return toResWithUnread(saved, counselorId);
    }

    @Transactional
    public ChatSessionListItemRes markRead(Long roomId, Long myUserId) {
        // 현재 시점 또는 “마지막 메시지 시각”을 기준으로 읽음 처리(여기는 B안 구현체에서 결정)
        chatReadStateService.touchReadAt(roomId, myUserId);

        ChatSession s = chatSessionRepository.findById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("채팅방이 존재하지 않습니다. roomId=" + roomId));

        return toResWithUnread(s, myUserId);
    }

    private ChatSessionListItemRes toResWithUnread(ChatSession s, Long myUserId) {
        long unread = chatUnreadCountService.countUnread(roomId(s), myUserId);
        return new ChatSessionListItemRes(
                s.getId(),
                s.getUserId(),
                s.getCounselorId(),
                s.getStatus(),
                s.getQueuedAt(),
                s.getAssignedAt(),
                s.getStartedAt(),
                s.getEndedAt(),
                unread
        );
    }

    private Long roomId(ChatSession s) {
        return s.getId();
    }
}
