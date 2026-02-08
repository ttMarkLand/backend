package com.example.demo.domain.chat.repository.mongo;

import com.example.demo.domain.chat.document.ChatMessage;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ChatMessageMongoRepository extends MongoRepository<ChatMessage, String> {
    List<ChatMessage> findByRoomIdOrderByCreatedAtAsc(Long sessionId);

    long countByRoomIdAndCreatedAtAfterAndSenderUserIdNot(Long roomId, java.time.Instant after, Long senderUserIdNot);
}
