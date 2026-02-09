package com.example.demo.domain.chat.repository.mongo;

import com.example.demo.domain.chat.document.ChatReadState;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface ChatReadStateRepository extends MongoRepository<ChatReadState, String> {
    Optional<ChatReadState> findByRoomIdAndUserId(Long roomId, Long userId);
}
