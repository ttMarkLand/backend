package com.example.demo.domain.chat.service;

import com.example.demo.domain.chat.dto.ChatSessionListItemRes;
import com.example.demo.domain.chat.dto.ChatSessionStartRes;
import com.example.demo.domain.chat.entity.ChatSession;
import com.example.demo.domain.chat.repository.ChatSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatSessionService {

    private final ChatSessionRepository chatSessionRepository;
    private final ChatUnreadCountService unreadCountService;
    private final SimpMessagingTemplate messagingTemplate;

    // ✅ 학생: 상담 시작 (WAITING 방 생성 + 상담사에게 inquiries 알림)
    @Transactional
    public ChatSessionStartRes start(Long userId) {
        ChatSession session = ChatSession.createWaiting(userId);
        session.setUserId(userId);
        session.setStatus("WAITING");

        ChatSession saved = chatSessionRepository.save(session);

        // ✅ 커밋 이후에 상담사들에게 "새 상담요청" WS 알림
        Runnable publish = () -> messagingTemplate.convertAndSend(
                "/topic/admin/inquiries",
                java.util.Map.of(
                        "sessionId", saved.getId(),
                        "roomId", saved.getId(),
                        "senderType", "SYSTEM",
                        "senderUserId", userId,
                        "messageType", "TEXT",
                        "content", "새 상담 요청",
                        "createdAt", java.time.Instant.now().toString()
                )
        );

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    publish.run();
                }
            });
        } else {
            // 혹시 트랜잭션이 없으면 즉시 발송
            publish.run();
        }

        return new ChatSessionStartRes(
                saved.getId(),
                saved.getStatus(),
                saved.getQueuedAt(),
                saved.getStartedAt(),
                saved.getUserId(),
                saved.getCounselorId()
        );
    }

    // 상담사: 수락 (startedAt 세팅 = ACTIVE)
    @Transactional
    public ChatSessionStartRes accept(Long roomId, Long counselorId) {
        ChatSession session = chatSessionRepository.findById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("채팅방이 없습니다. roomId=" + roomId));

        if (session.getEndedAt() != null) {
            throw new IllegalStateException("이미 종료된 채팅방입니다.");
        }
        if (session.getStartedAt() != null) {
            // 이미 수락되어 진행중
            return new ChatSessionStartRes(
                    session.getId(),
                    session.getStatus(),
                    session.getQueuedAt(),
                    session.getStartedAt(),
                    session.getUserId(),
                    session.getCounselorId()
            );
        }

        // 아직 배정 안된 방이면 배정
        if (session.getCounselorId() == null) {
            session.setCounselorId(counselorId);
            session.setAssignedAt(LocalDateTime.now());
        } else if (!session.getCounselorId().equals(counselorId)) {
            throw new IllegalStateException("이미 다른 상담사에게 배정된 방입니다.");
        }

        session.setStartedAt(LocalDateTime.now());
        session.setStatus("ACTIVE");

        ChatSession saved = chatSessionRepository.save(session);

        // 학생/상담사에게 수락 알림 (/user/queue/reply)
        // convertAndSendToUser의 user 값은 "Principal name"과 매칭되어야 함.
        // 네 프로젝트에서 Principal을 userId 기반으로 쓰고 있다면 아래처럼 userId 문자열로 보내면 됨.
        String studentUserKey = String.valueOf(saved.getUserId());
        String counselorUserKey = String.valueOf(counselorId);

        messagingTemplate.convertAndSendToUser(studentUserKey, "/queue/reply", java.util.Map.of(
                "type", "SESSION_ACCEPTED",
                "roomId", saved.getId(),
                "startedAt", saved.getStartedAt().toString()
        ));
        messagingTemplate.convertAndSendToUser(counselorUserKey, "/queue/reply", java.util.Map.of(
                "type", "SESSION_ACCEPTED",
                "roomId", saved.getId(),
                "startedAt", saved.getStartedAt().toString()
        ));

        return new ChatSessionStartRes(
                saved.getId(),
                saved.getStatus(),
                saved.getQueuedAt(),
                saved.getStartedAt(),
                saved.getUserId(),
                saved.getCounselorId()
        );
    }

    @Transactional(readOnly = true)
    public List<ChatSessionListItemRes> mySessions(Long userId) {
        List<ChatSession> sessions = chatSessionRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return sessions.stream()
                .map(s -> new ChatSessionListItemRes(
                        s.getId(),
                        s.getUserId(),
                        s.getCounselorId(),
                        s.getStatus(),
                        s.getQueuedAt(),
                        s.getAssignedAt(),
                        s.getStartedAt(),
                        s.getEndedAt(),
                        unreadCountService.countUnread(s.getId(), userId)
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ChatSessionListItemRes> counselorInbox(Long counselorId) {
        List<ChatSession> sessions = chatSessionRepository.findCounselorInbox(counselorId);

        return sessions.stream()
                .map(s -> {
                    long unread = 0;
                    // 상담사가 참여자(배정+수락)인 경우만 unreadCount 계산
                    if (s.getCounselorId() != null && s.getCounselorId().equals(counselorId)) {
                        unread = unreadCountService.countUnread(s.getId(), counselorId);
                    }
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
                })
                .toList();
    }
}
