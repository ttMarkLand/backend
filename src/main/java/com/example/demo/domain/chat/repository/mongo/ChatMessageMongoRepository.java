package com.example.demo.domain.chat.repository.mongo;

import com.example.demo.domain.chat.document.ChatMessage;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.Instant;
import java.util.List;

public interface ChatMessageMongoRepository extends MongoRepository<ChatMessage, String> {
    List<ChatMessage> findByRoomIdOrderByCreatedAtAsc(Long sessionId);

    long countByRoomIdAndCreatedAtAfterAndSenderUserIdNot(Long roomId, Instant createdAt, Long senderUserIdNot);

    // (선택) 히스토리 가져오는 용도도 보통 같이 둠
    // List<ChatMessage> findByRoomIdOrderByCreatedAtAsc(Long roomId);
}
