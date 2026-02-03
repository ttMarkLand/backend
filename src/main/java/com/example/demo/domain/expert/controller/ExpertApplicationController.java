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
@RequestMapping("/api/expert")
public class ExpertApplicationController {

    private final ExpertApplicationService expertApplicationService;

    @PostMapping("/application")
    public ResponseEntity<ExpertApplicationRes> apply(
            @RequestParam Long userId,
            @RequestBody @Valid ExpertApplyReq req
    ) {
        ExpertApplicationRes response = expertApplicationService.apply(userId, req);
        return ResponseEntity.status(201).body(response);
    }
}

