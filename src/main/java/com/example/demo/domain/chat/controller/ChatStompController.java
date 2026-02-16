package com.example.demo.domain.chat.controller;

import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.chat.document.ChatMessage;
import com.example.demo.domain.chat.dto.ChatMessagePayload;
import com.example.demo.domain.chat.dto.ChatRoomEventDto;
import com.example.demo.domain.chat.dto.ChatSessionAccessView;
import com.example.demo.domain.chat.service.ChatReadStateService;
import com.example.demo.domain.chat.service.ChatSessionAccessService;
import com.example.demo.domain.chat.repository.mongo.ChatMessageMongoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class ChatStompController {

    private final SimpMessagingTemplate messagingTemplate;
    private final ChatSessionAccessService chatSessionAccessService;

    // ✅ Mongo 저장
    private final ChatMessageMongoRepository chatMessageMongoRepository;

    // ✅ unreadCount 계산용 read-state 갱신
    private final ChatReadStateService chatReadStateService;

    @MessageMapping("/chat/send/{roomId}")
    public void sendChat(@DestinationVariable Long roomId, ChatMessagePayload payload, Authentication auth) {
        System.out.println("[sendChat] roomId=" + roomId
                + " principalId=" + payload.senderUserId()
                + " authorities=" + auth.getAuthorities());

        if (auth == null || !(auth.getPrincipal() instanceof CustomUserDetails cud)) {
            return;
        }

        Long myUserId = cud.getId();

        boolean isCounselor = auth.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .anyMatch(r ->
                        "ROLE_COUNSELOR".equalsIgnoreCase(r)
                                || "ROLE_ADMIN_COUNSEL".equalsIgnoreCase(r)
                                || "ROLE_ADMIN_COUNSELOR".equalsIgnoreCase(r)
                                || "ROLE_COUNSEL".equalsIgnoreCase(r)
                );

        ChatSessionAccessView session = chatSessionAccessService.mustGetAccessView(roomId);

        // ✅ ACTIVE 전(= startedAt null)에는 전송 금지 (연결 끊지 말고 errors로 안내)
        if (!chatSessionAccessService.canSendMessage(session, isCounselor, myUserId)) {

            // 프론트의 errors 배열로 들어가도록 "ChatMessagePayload 형태"로 에러를 보내는 게 안전
            ChatMessagePayload err = ChatMessagePayload.systemError(
                    roomId,
                    myUserId,
                    "상담이 아직 시작되지 않았습니다. 상담사가 수락한 뒤에 메시지를 보낼 수 있습니다."
            );

            // ✅ 본인에게만
            // 주의: convertAndSendToUser의 user는 "Principal name" 기준으로 라우팅됨.
            // 너 프로젝트에서 Principal name을 userId로 맞춰놨다면 String.valueOf(myUserId)로 OK.
            messagingTemplate.convertAndSendToUser(
                    String.valueOf(myUserId),
                    "/queue/errors",
                    err
            );
            return;
        }

        // =========================
        // ✅ 여기부터는 저장 + 브로드캐스트
        // =========================

        // createdAt 보정
        Instant createdAt = payload.createdAt() != null ? payload.createdAt() : Instant.now();

        // ✅ senderUserId / senderType은 클라이언트 값을 신뢰하지 말고 auth 기준으로 덮어쓰기
        Long senderUserId = myUserId;
        String senderType = isCounselor ? "COUNSELOR" : "USER";

        String openKey = (payload.openKey() == null || payload.openKey().isBlank())
                ? java.util.UUID.randomUUID().toString()
                : payload.openKey();

        List<ChatMessage.AttachmentInfo> atts =
                (payload.attachments() == null) ? List.of() : payload.attachments();

        ChatMessage saved = chatMessageMongoRepository.save(
                ChatMessage.builder()
                        .roomId(roomId)
                        .sessionId(roomId) // 호환용. 필요 없으면 제거 가능
                        .openKey(openKey)
                        .senderType(senderType)
                        .senderUserId(senderUserId)
                        .messageType(payload.messageType())
                        .content(payload.content())
                        .createdAt(createdAt)
                        .attachments(atts)
                        .build()
        );

        // ✅ 보낸 사람은 즉시 읽음 처리
        chatReadStateService.touchSenderReadAt(roomId, myUserId, createdAt);

        // ✅ room 구독자에게 broadcast
        messagingTemplate.convertAndSend(
                "/topic/chat/" + roomId,
                saved
        );

        // =========================
        // ✅ 여기부터 목록 갱신용 room-events 발송
        // =========================

        Long studentId = session.getUserId();
        Long counselorId = session.getCounselorId(); // active면 보통 존재
        LocalDateTime startedAt = session.getStartedAt();
        LocalDateTime endedAt = session.getEndedAt();
        String status = session.getStatus();

        String msgType = payload.messageType() != null ? payload.messageType() : "TEXT";
        String preview = buildPreview(msgType, payload.content());

        // "상대방"에게 unread +1, "나"에게 unread +0(정렬/미리보기 갱신 용도)
        Integer deltaToCounselor = 0;
        Integer deltaToStudent = 0;

        if (senderType.equals("USER")) {
            deltaToCounselor = 1;
            deltaToStudent = 0;
        } else {
            deltaToStudent = 1;
            deltaToCounselor = 0;
        }

        // 학생에게
        ChatRoomEventDto evToStudent = ChatRoomEventDto.message(
                roomId,
                studentId,
                counselorId,
                status,
                startedAt,
                endedAt,
                deltaToStudent,
                openKey,
                msgType,
                preview,
                createdAt,
                senderUserId,
                senderType
        );
        messagingTemplate.convertAndSendToUser(
                String.valueOf(studentId),
                "/queue/room-events",
                evToStudent
        );

        // 상담사에게(상담사 지정되어 있을 때)
        if (counselorId != null) {
            ChatRoomEventDto evToCounselor = ChatRoomEventDto.message(
                    roomId,
                    studentId,
                    counselorId,
                    status,
                    startedAt,
                    endedAt,
                    deltaToCounselor,
                    openKey,
                    msgType,
                    preview,
                    createdAt,
                    senderUserId,
                    senderType
            );
            messagingTemplate.convertAndSendToUser(
                    String.valueOf(counselorId),
                    "/queue/room-events",
                    evToCounselor
            );
        }
    }

    private static String buildPreview(String messageType, String content) {
        if (messageType == null) return "";
        return switch (messageType) {
            case "IMAGE" -> "[이미지]";
            case "FILE" -> "[파일]";
            default -> {
                String c = (content == null) ? "" : content.trim();
                if (c.length() > 60) yield c.substring(0, 60) + "…";
                yield c;
            }
        };
    }
}