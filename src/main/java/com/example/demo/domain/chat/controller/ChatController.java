package com.example.demo.domain.chat.controller;

import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.chat.document.ChatMessage;
import com.example.demo.domain.chat.dto.ChatFlowsResponseDto;
import com.example.demo.domain.chat.dto.ChatMessageDto;
import com.example.demo.domain.chat.dto.ChatMessageRequest;
import com.example.demo.domain.chat.dto.ChatRoomEventDto;
import com.example.demo.domain.chat.service.ChatFlowsService;
import com.example.demo.domain.chat.service.ChatService;
import com.example.demo.domain.counselor.service.CounselorAbsenceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

@Slf4j
@RestController
@RequestMapping("/chatTalk")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
public class ChatController {

    private final ChatFlowsService chatFlowsService;
    private final ChatService chatService;
    private final SimpMessageSendingOperations messagingTemplate;

    // root 메뉴 가져오기
    @GetMapping("/root")
    public ResponseEntity<List<ChatFlowsResponseDto>> getRootMenu(){
        List<ChatFlowsResponseDto> rootMenu = chatFlowsService.getRootMenu();
        return ResponseEntity.ok(rootMenu);
    }

    // 버튼 클릭 시 다음 단계 가져오기
    @GetMapping("/next/{parentId}")
    public ResponseEntity<List<ChatFlowsResponseDto>> getNextStep(@PathVariable("parentId") Long parentId) {
        log.info("Fetching next steps for parentId: {}", parentId);
        List<ChatFlowsResponseDto> nextSteps = chatFlowsService.getNextStep(parentId);
        return ResponseEntity.ok(nextSteps);
    }

    /* ------------ 실시간 채팅 상담 ------------  */
    // 학생의 문의 처리(관리자 알림 포함)
    @MessageMapping("/inquiry/send")
    public void sendInquiry(@Payload ChatMessageRequest request, Principal principal) {
        CustomUserDetails cud = requireCustomUserDetails(principal);
        Long senderId = cud.getId();

        // 서비스 호출 (sessionId는 dto에서 가져옴)
        ChatMessage savedDoc = chatService.saveMessage(
                request.getSessionId(), // DTO에서 가져온 세션 ID
                senderId,           // 헤더(토큰)에서 가져온 유저 ID
                "USER",
                request.getContent(),
                request.getMessageType(),
                request.getOpenKey()
        );

        // 응답 Dto로 변환, 엔티티로 바로 보내지않고 프론트용 Response로 변환하기
        ChatMessageDto response = ChatMessageDto.from(savedDoc);

        // 브로드캐스팅(response 전송)
        // 관리자 채널(상담 요청 목록용)
        messagingTemplate.convertAndSend("/topic/admin/inquiries", response);

        // 학생 개인채널(채팅방 화면 갱신용, 세션 토픽 하나로만 구독)
        messagingTemplate.convertAndSend("/topic/chat/session/" + request.getSessionId(), response);

        // 상담사 목록 즉시 삽입/미읽음 +1 용 room-event
        String msgType = request.getMessageType() != null ? request.getMessageType() : "TEXT";
        String preview = (request.getContent() == null) ? "" : request.getContent().trim();
        if (preview.length() > 60) preview = preview.substring(0, 60) + "…";

        ChatRoomEventDto ev = ChatRoomEventDto.inquiry(
                request.getSessionId(),
                senderId,
                "WAITING",
                1,
                request.getOpenKey(),
                msgType,
                preview,
                Instant.now(),
                senderId,
                "USER"
        );

        messagingTemplate.convertAndSend("/topic/admin/room-events", ev);
    }

    @MessageMapping("/inquiry/reply/{studentId}")
    public void replyInquiry(@DestinationVariable Long studentId,
                             @Payload ChatMessageRequest request,
                             Principal principal){
        CustomUserDetails cud = requireCustomUserDetails(principal);
        Long counselorId = cud.getId();

        Long realStudentId = chatService.getStudentIdBySessionId(request.getSessionId());
        if (!Objects.equals(realStudentId, studentId)) {
            throw new MessageDeliveryException("studentId mismatch with sessionId");
        }

        ChatMessage savedDoc = chatService.saveMessage(
                request.getSessionId(), // DTO에서 가져온 세션 ID
                counselorId,           // 헤더(토큰)에서 가져온 유저 ID
                "COUNSELOR",
                request.getContent(),
                request.getMessageType(),
                request.getOpenKey()
        );

        ChatMessageDto response = ChatMessageDto.from(savedDoc);

        messagingTemplate.convertAndSend("/topic/chat/session/" + request.getSessionId(), response);
    }

    // ====== 공통 유틸 ======

    private CustomUserDetails requireCustomUserDetails(Principal principal) {
        if (principal == null) {
            throw new MessageDeliveryException("User must be authenticated");
        }
        if (!(principal instanceof Authentication auth)) {
            throw new MessageDeliveryException("Principal is not Authentication");
        }
        Object p = auth.getPrincipal();
        if (!(p instanceof CustomUserDetails cud)) {
            throw new MessageDeliveryException("Principal is not CustomUserDetails");
        }
        return cud;
    }

}
