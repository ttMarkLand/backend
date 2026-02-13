package com.example.demo.domain.chat.controller;

import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.chat.document.ChatMessage;
import com.example.demo.domain.chat.dto.ChatSessionAccessView;
import com.example.demo.domain.chat.repository.mongo.ChatMessageMongoRepository;
import com.example.demo.domain.chat.service.ChatSessionAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/chat/messages")
public class ChatMessageController {

    private final ChatMessageMongoRepository chatMessageMongoRepository;
    private final ChatSessionAccessService chatSessionAccessService;

    @GetMapping("/{roomId}")
    public List<ChatMessage> getRoomMessages(@PathVariable Long roomId, Authentication auth) {
        if (auth == null || !(auth.getPrincipal() instanceof CustomUserDetails cud)) {
            throw new IllegalStateException("unauthorized"); // 너희 예외 체계에 맞게 교체
        }

        Long myUserId = cud.getId();
        boolean isCounselor = auth.getAuthorities().stream()
                .anyMatch(a -> {
                    String r = a.getAuthority();
                    return "ROLE_COUNSELOR".equalsIgnoreCase(r)
                            || "ROLE_ADMIN_COUNSEL".equalsIgnoreCase(r)
                            || "ROLE_ADMIN_COUNSELOR".equalsIgnoreCase(r)
                            || "ROLE_COUNSEL".equalsIgnoreCase(r);
                });

        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equalsIgnoreCase(a.getAuthority()));

        // 접근권한 검증(네가 이미 만든 AccessView 기반)
        ChatSessionAccessView session = chatSessionAccessService.mustGetAccessView(roomId);

        // 여기서 “이 유저가 이 방을 볼 수 있는가” 검증 로직을 반드시 태워야 함
        // (너 프로젝트의 canSendMessage / canReadMessage 같은 메서드가 있으면 그걸 사용)
        chatSessionAccessService.assertCanRead(session, isCounselor, isAdmin, myUserId);

        return chatMessageMongoRepository.findByRoomIdOrderByCreatedAtAsc(roomId);
    }
}
