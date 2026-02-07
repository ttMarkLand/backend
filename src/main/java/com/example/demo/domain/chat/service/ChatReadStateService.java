package com.example.demo.domain.chat.service;

import com.example.demo.domain.chat.document.ChatReadState;
import com.example.demo.domain.chat.repository.mongo.ChatReadStateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class ChatReadStateService {

    private final ChatReadStateRepository readStateRepository;

    public void markRead(Long roomId, Long userId) {
        String id = ChatReadState.makeId(roomId, userId);
        Instant now = Instant.now();

        ChatReadState rs = readStateRepository.findById(id).orElseGet(() ->
                ChatReadState.builder()
                        .id(id)
                        .roomId(roomId)
                        .userId(userId)
                        .lastReadAt(now)
                        .updatedAt(now)
                        .build()
        );

        rs.setLastReadAt(now);
        rs.setUpdatedAt(now);
        readStateRepository.save(rs);
    }

    public void touchSenderReadAt(Long roomId, Long userId, Instant createdAt) {
        String id = ChatReadState.makeId(roomId, userId);

        ChatReadState rs = readStateRepository.findById(id).orElseGet(() ->
                ChatReadState.builder()
                        .id(id)
                        .roomId(roomId)
                        .userId(userId)
                        .lastReadAt(createdAt)
                        .updatedAt(createdAt)
                        .build()
        );

        rs.setLastReadAt(createdAt);
        rs.setUpdatedAt(Instant.now());
        readStateRepository.save(rs);
    }
}
