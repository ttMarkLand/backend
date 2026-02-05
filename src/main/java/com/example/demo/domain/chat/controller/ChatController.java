package com.example.demo.domain.chat.controller;

import com.example.demo.base.config.StompPrincipal;
import com.example.demo.domain.chat.dto.ChatFlowsResponseDto;
import com.example.demo.domain.chat.service.ChatFlowsService;
import com.example.demo.domain.counselor.service.CounselorAbsenceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/chatTalk")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
public class ChatController {

    private final ChatFlowsService chatFlowsService;
    private final SimpMessagingTemplate messagingTemplate;
    private final CounselorAbsenceService counselorAbsenceService;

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
    @MessageMapping("/inquiry/send")
    public void handleInquiry(String content, StompPrincipal principal){

    }


}
