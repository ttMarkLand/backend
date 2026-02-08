package com.example.demo.domain.chat.controller;

import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.chat.dto.ChatSessionListItemRes;
import com.example.demo.domain.chat.service.ChatCounselorSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/chat-session")
public class ChatCounselorSessionController {

    private final ChatCounselorSessionService chatCounselorSessionService;

    @GetMapping("/inbox")
    public List<ChatSessionListItemRes> inbox(Authentication auth) {
        Long counselorId = ((CustomUserDetails) auth.getPrincipal()).getId();
        return chatCounselorSessionService.getInbox(counselorId);
    }

    @PostMapping("/{roomId}/accept")
    public ChatSessionListItemRes accept(@PathVariable Long roomId, Authentication auth) {
        Long counselorId = ((CustomUserDetails) auth.getPrincipal()).getId();
        return chatCounselorSessionService.accept(roomId, counselorId);
    }

    @PostMapping("/{roomId}/read")
    public ChatSessionListItemRes markRead(@PathVariable Long roomId, Authentication auth) {
        Long myUserId = ((CustomUserDetails) auth.getPrincipal()).getId();
        return chatCounselorSessionService.markRead(roomId, myUserId);
    }
}
