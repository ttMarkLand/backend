package com.example.demo.domain.counselor.controller;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.chat.dto.ChatAttachmentPresignDownloadReq;
import com.example.demo.domain.chat.dto.ChatAttachmentPresignDownloadRes;
import com.example.demo.domain.chat.dto.ChatAttachmentPresignReq;
import com.example.demo.domain.chat.dto.ChatAttachmentPresignRes;
import com.example.demo.domain.chat.service.ChatAttachmentPresignService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/chat/attachments")
public class ChatAttachmentController {

    private final ChatAttachmentPresignService chatAttachmentPresignService;

    @PostMapping("/presign")
    public ChatAttachmentPresignRes presign(
            @RequestBody @Valid ChatAttachmentPresignReq req,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        if (user == null) throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");

        boolean isCounselor = user.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority() != null && a.getAuthority().toUpperCase().contains("COUNSEL"));

        return chatAttachmentPresignService.presignUpload(req, user.getId(), isCounselor);
    }

    @PostMapping("/presign-download")
    public ChatAttachmentPresignDownloadRes presignDownload(
            @RequestBody @Valid ChatAttachmentPresignDownloadReq req,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        if (user == null) throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");

        boolean isCounselor = user.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority() != null && a.getAuthority().toUpperCase().contains("COUNSEL"));

        return chatAttachmentPresignService.presignDownload(req, user.getId(), isCounselor);
    }
}
