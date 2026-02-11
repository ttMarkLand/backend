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
        // ✅ status 문자열 대신 startedAt으로 ACTIVE 판정
        return session.startedAt() != null;
    }

    public boolean canSendMessage(ChatSessionAccessView session, boolean isCounselor, Long myUserId) {
        if (session.startedAt() == null) return false;
        if (session.endedAt() != null) return false;

        if (isCounselor) {
            return canCounselorSubscribe(session, myUserId);
        }
        return canStudentSubscribe(session, myUserId);
    }

    public boolean canReadMessage(ChatSessionAccessView session, boolean isCounselor, boolean isAdmin, Long myUserId) {
        if (myUserId == null) return false;

        // (선택) 관리자면 모든 방 허용
        if (isAdmin) return true;

        // 학생(비상담사): 본인 방만
        if (!isCounselor) {
            return Objects.equals(session.userId(), myUserId);
        }

        // 상담사: 배정된 방만
        return session.counselorId() != null && Objects.equals(session.counselorId(), myUserId);
    }

    public void assertCanRead(ChatSessionAccessView session, boolean isCounselor, boolean isAdmin, Long myUserId) {
        if (!canReadMessage(session, isCounselor, isAdmin, myUserId)) {
            throw new AccessDeniedException("forbidden: cannot read messages. roomId=" + session.id() + ", userId=" + myUserId);
        }
    }
}
