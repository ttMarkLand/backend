package com.example.demo.domain.chat.service;

import com.example.demo.domain.chat.document.ChatMessage;
import com.example.demo.domain.chat.repository.mongo.ChatReadStateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class ChatUnreadCountService {

    private final MongoTemplate mongoTemplate;
    private final ChatReadStateRepository readStateRepository;

    public long countUnread(Long roomId, Long userId) {
        Instant lastReadAt = readStateRepository.findByRoomIdAndUserId(roomId, userId)
                .map(rs -> rs.getLastReadAt() == null ? Instant.EPOCH : rs.getLastReadAt())
                .orElse(Instant.EPOCH);

        Query q = new Query();
        q.addCriteria(
                Criteria.where("roomId").is(roomId)
                        .and("createdAt").gt(lastReadAt)
                        .and("senderUserId").ne(userId)
        );

        return mongoTemplate.count(q, ChatMessage.class);
    }
}