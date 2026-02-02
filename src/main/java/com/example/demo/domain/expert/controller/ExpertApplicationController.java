package com.example.demo.domain.expert.controller;

import com.example.demo.domain.expert.dto.ExpertApplicationRes;
import com.example.demo.domain.expert.dto.ExpertApplyReq;
import com.example.demo.domain.expert.service.ExpertApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/expert-applications")
public class ExpertApplicationController {

    private final ExpertApplicationService expertApplicationService;

    // ✅ 전문가 신청 (application/json)
    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ExpertApplicationRes> apply(
            @RequestParam Long userId,           // TODO: 추후 인증 붙이면 제거하고 서버에서 추출
            @RequestBody @Valid ExpertApplyReq req
    ) {
        ExpertApplicationRes response = expertApplicationService.apply(userId, req);
        return ResponseEntity.status(201).body(response);
    }
}
