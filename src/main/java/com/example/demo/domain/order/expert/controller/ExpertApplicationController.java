package com.example.demo.domain.order.expert.controller;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.order.expert.dto.ExpertApplicationRes;
import com.example.demo.domain.order.expert.dto.ExpertApplyReq;
import com.example.demo.domain.order.expert.service.ExpertApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/expert")
public class ExpertApplicationController {

    private final ExpertApplicationService expertApplicationService;

    /**
     * 전문가 신청
     * - 권한은 SecurityConfig에서 ROLE_USER로 제어
     */
    @PostMapping("/application")
    public ResponseEntity<ExpertApplicationRes> apply(
            @Valid @RequestBody ExpertApplyReq req,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        }

        Long userId = user.getId();
        ExpertApplicationRes response = expertApplicationService.apply(userId, req);
        return ResponseEntity.status(201).body(response);
    }
}
