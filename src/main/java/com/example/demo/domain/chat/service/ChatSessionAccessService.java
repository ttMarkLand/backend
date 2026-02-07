package com.example.demo.domain.chat.service;

import com.example.demo.domain.chat.entity.ChatSession;
import com.example.demo.domain.chat.repository.ChatSessionAccessView;
import com.example.demo.domain.chat.repository.ChatSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChatSessionAccessService {
    private final ChatSessionRepository chatSessionRepository;

    public ChatSessionAccessView mustGetAccessView(Long roomId) {
        return chatSessionRepository.findAccessViewById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("채팅방이 존재하지 않습니다. roomId=" + roomId));
    }

    public boolean canStudentSubscribe(ChatSessionAccessView session, Long myUserId) {
        return session.getUserId() != null && session.getUserId().equals(myUserId);
    }

    public boolean canCounselorSubscribe(ChatSessionAccessView session, Long myUserId) {
        return session.getCounselorId() != null && session.getCounselorId().equals(myUserId);
    }

    public boolean isActive(ChatSessionAccessView session) {
        // ✅ status 문자열 대신 startedAt으로 ACTIVE 판정
        return session.getStartedAt() != null;
    }

    public boolean canSendMessage(ChatSessionAccessView session, boolean isCounselor, Long myUserId) {
        if (!isActive(session)) return false;

        if (isCounselor) {
            return canCounselorSubscribe(session, myUserId);
        }
        return canStudentSubscribe(session, myUserId);
    }
}
