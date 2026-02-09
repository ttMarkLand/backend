package com.example.demo.domain.chat.service;

import com.example.demo.domain.chat.document.ChatReadState;
import com.example.demo.domain.chat.repository.mongo.ChatMessageMongoRepository;
import com.example.demo.domain.chat.repository.mongo.ChatReadStateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

        // lastReadAt이 뒤로 가면 안됨(레이스/지연 패킷 대비)
        Instant prev = state.getLastReadAt() == null ? Instant.EPOCH : state.getLastReadAt();
        Instant nextLastReadAt = (readAt != null && readAt.isAfter(prev)) ? readAt : prev;

        ChatReadState saved = ChatReadState.builder()
                .id(state.getId())
                .roomId(state.getRoomId())
                .userId(state.getUserId())
                .lastReadAt(nextLastReadAt)
                .updatedAt(Instant.now())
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
        touchReadAt(roomId, senderUserId, createdAt != null ? createdAt : Instant.now());
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(Long roomId, Long userId) {
        String id = ChatReadState.makeId(roomId, userId);

        Instant lastReadAt = readStateRepository.findById(id)
                .map(ChatReadState::getLastReadAt)
                .orElse(Instant.EPOCH);

        // ✅ 내 lastReadAt 이후, 그리고 내가 보낸 게 아닌 메시지만 count
        return chatMessageMongoRepository.countByRoomIdAndCreatedAtAfterAndSenderUserIdNot(roomId, lastReadAt, userId);
    }

}
