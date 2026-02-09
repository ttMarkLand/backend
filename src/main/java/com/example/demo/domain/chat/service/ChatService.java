package com.example.demo.domain.chat.service;

import com.example.demo.domain.chat.document.ChatMessage;
import com.example.demo.domain.chat.repository.ChatSessionRepository;
import com.example.demo.domain.chat.repository.mongo.ChatMessageMongoRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatSessionRepository chatSessionRepository;
    private final ChatMessageMongoRepository chatMessageMongoRepository;
    private final MongoTemplate mongoTemplate;

    // 이 메서드 하나로 모든 메시지 저장 로직 커버 가능(재사용성 증가)
    public ChatMessage saveMessage(Long sessionId, Long senderId, String senderType, String content, String messageType, String openKey) {
        ChatMessage message = ChatMessage.builder()
                .sessionId(sessionId)
                .senderUserId(senderId)
                .senderType(senderType)
                .content(content)
                .messageType(messageType) // TEXT, IMAGE 등
                .openKey(openKey)
                .createdAt(Instant.now())
                .readUserIds(List.of(senderId)) // 발송 시점에 보낸 사람만 읽음 처리
                .build();

        return chatMessageMongoRepository.save(message);
    }

    // 메시지 읽음 처리(여러개 쌓여있으면 일괄 업데이트)
    // 사용자가 방에 입장하거나 메시지를 확인했을 때 호출될 메소드
    public void markMessageAsRead(Long sessionId, Long userId){
        // 해당 채팅방(세션) 내의 메시지 중 readUserId 배열에 내 ID가 없는것들
        Query query = new Query(Criteria.where("sessionId").is(sessionId)
                .and("readUserIds").ne(userId));

        // 내 ID를 배열에 추가(addToSet : 중복 방지 연산자)
        Update update = new Update().addToSet("readUserIds", userId);

        mongoTemplate.updateMulti(query, update, ChatMessage.class);
    }

    @Transactional(readOnly = true)
    public Long getStudentIdBySessionId(Long sessionId) {
        if (sessionId == null) {
            throw new MessageDeliveryException("sessionId is required");
        }

        Long studentId = chatSessionRepository.findUserIdBySessionId(sessionId)
                .orElseThrow(() -> new MessageDeliveryException("chat session not found: " + sessionId));

        if (studentId == null) {
            throw new MessageDeliveryException("studentId is null for sessionId: " + sessionId);
        }

        return studentId;
    }

}
