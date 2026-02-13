package com.example.demo.domain.chat.controller;

import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.chat.document.ChatReadState;
import com.example.demo.domain.chat.dto.ChatSessionListItemRes;
import com.example.demo.domain.chat.dto.ChatSessionStartRes;
import com.example.demo.domain.chat.repository.ChatSessionRepository;
import com.example.demo.domain.chat.service.ChatReadStateService;
import com.example.demo.domain.chat.service.ChatSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/chat/session")
public class ChatSessionController {

    private final ChatSessionService chatSessionService;
    private final ChatReadStateService chatReadStateService;

    // 학생: 상담 시작
    @PostMapping("/start")
    public ChatSessionStartRes start(
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        return chatSessionService.start(user.getId());
    }

    // 상담사: 수락
    @PostMapping("/{roomId}/accept")
    public ChatSessionStartRes accept(
            @PathVariable Long roomId,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        return chatSessionService.accept(roomId, user.getId());
    }

    // 학생: 내 방 목록 + unreadCount
    @GetMapping("/my")
    public List<ChatSessionListItemRes> my(
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        return chatSessionService.mySessions(user.getId());
    }

    // 상담사: inbox 목록 + unreadCount
    @GetMapping("/counselor/inbox")
    public List<ChatSessionListItemRes> counselorInbox(
            @AuthenticationPrincipal CustomUserDetails cud
    ) {
        return chatSessionService.counselorInbox(cud.getId());
    }

    // 읽음 처리
    @PostMapping("/{roomId}/read")
    public void read(
            @PathVariable Long roomId,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        chatReadStateService.touchReadAt(roomId, user.getId());
    }
}