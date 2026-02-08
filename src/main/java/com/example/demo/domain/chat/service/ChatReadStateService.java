package com.example.demo.domain.chat.service;

import com.example.demo.domain.chat.document.ChatReadState;
import com.example.demo.domain.chat.repository.mongo.ChatMessageMongoRepository;
import com.example.demo.domain.chat.repository.mongo.ChatReadStateRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class ChatReadStateService {

    private final ChatReadStateRepository readStateRepository;
    private final ChatMessageMongoRepository chatMessageMongoRepository;

    @Transactional
    public void touchReadAt(Long roomId, Long userId, Instant readAt) {
        ChatReadState state = readStateRepository.findByRoomIdAndUserId(roomId, userId)
                .orElseGet(() -> ChatReadState.builder()
                        .roomId(roomId)
                        .userId(userId)
                        .lastReadAt(Instant.EPOCH)
                        .updatedAt(Instant.EPOCH)
                        .build());

        ChatReadState saved = ChatReadState.builder()
                .id(state.getId())
                .roomId(state.getRoomId())
                .userId(state.getUserId())
                .lastReadAt(readAt)
                .build();

        readStateRepository.save(saved);
    }

    @Transactional
    public void touchReadAt(Long roomId, Long userId) {
        touchReadAt(roomId, userId, Instant.now());
    }

    @Transactional
    public void touchSenderReadAt(Long roomId, Long senderUserId, Instant createdAt) {
        // 보낸 사람은 메시지 보낸 시각까지 읽은 것으로 처리
        touchReadAt(roomId, senderUserId, createdAt);
    }

    public long getUnreadCount(Long roomId, Long userId) {
        Instant lastReadAt = readStateRepository.findByRoomIdAndUserId(roomId, userId)
                .map(ChatReadState::getLastReadAt)
                .orElse(Instant.EPOCH);

        // ✅ 내 lastReadAt 이후, 그리고 내가 보낸 게 아닌 메시지만 count
        return chatMessageMongoRepository.countByRoomIdAndCreatedAtAfterAndSenderUserIdNot(roomId, lastReadAt, userId);
    }

}
