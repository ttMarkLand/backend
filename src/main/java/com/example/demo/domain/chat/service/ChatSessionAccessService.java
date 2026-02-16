package com.example.demo.domain.chat.service;

import com.example.demo.domain.chat.dto.ChatSessionAccessView;
import com.example.demo.domain.chat.entity.ChatSession;
import com.example.demo.domain.chat.repository.ChatSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ChatSessionAccessService {
    private final ChatSessionRepository chatSessionRepository;

    public ChatSessionAccessView mustGetAccessView(Long roomId) {
        return chatSessionRepository.findAccessViewById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("채팅방이 존재하지 않습니다. roomId=" + roomId));
    }

    public boolean canStudentSubscribe(ChatSessionAccessView session, Long myUserId) {
        return session.userId() != null && session.userId().equals(myUserId);
    }

    public boolean canCounselorSubscribe(ChatSessionAccessView session, Long myUserId) {
        return session.counselorId() != null && session.counselorId().equals(myUserId);
    }

    public boolean isActive(ChatSessionAccessView session) {
        return session.startedAt() != null && session.endedAt() == null;
    }

    public boolean canSendMessage(ChatSessionAccessView session, boolean isCounselor, Long myUserId) {
        if (myUserId == null) return false;
        if (session.startedAt() == null) return false;
        if (session.endedAt() != null) return false;

        // "이 방의 참여자인가"로 판단, 역할로 판단 X.
        if (canStudentSubscribe(session, myUserId)) return true;
        if (canCounselorSubscribe(session, myUserId)) return true;

        return false;
    }

    public boolean canReadMessage(ChatSessionAccessView session, boolean isCounselor, boolean isAdmin, Long myUserId) {
        if (myUserId == null) return false;

        if (isAdmin) return true;

        // 학생 본인
        if (Objects.equals(session.userId(), myUserId)) return true;

        // 배정 상담사
        return session.counselorId() != null && Objects.equals(session.counselorId(), myUserId);
    }

    public void assertCanRead(ChatSessionAccessView session, boolean isCounselor, boolean isAdmin, Long myUserId) {
        if (!canReadMessage(session, isCounselor, isAdmin, myUserId)) {
            throw new AccessDeniedException(
                    "forbidden: cannot read messages. roomId=" + session.id() + ", userId=" + myUserId
            );
        }
    }
}
