package com.example.demo.domain.expert.controller;

import com.example.demo.domain.expert.dto.ExpertApplicationResponse;
import com.example.demo.domain.expert.dto.ExpertApplyRequest;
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

    // 전문가 신청 (multipart/form-data)
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ExpertApplicationResponse> apply(
            @RequestParam Long userId,
            @Valid @ModelAttribute ExpertApplyRequest req
    ) {
        ExpertApplicationResponse response = expertApplicationService.apply(userId, req);
        return ResponseEntity.status(201).body(response);
    }
}
