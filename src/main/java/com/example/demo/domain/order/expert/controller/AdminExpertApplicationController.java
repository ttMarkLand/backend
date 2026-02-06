package com.example.demo.domain.order.expert.controller;

import com.example.demo.base.enums.Status;
import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.order.expert.dto.AdminExpertApplicationDetailRes;
import com.example.demo.domain.order.expert.dto.AdminExpertApplicationListItemRes;
import com.example.demo.domain.order.expert.dto.RejectReq;
import com.example.demo.domain.order.expert.service.AdminExpertApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/expert/apps")
public class AdminExpertApplicationController {

    private final AdminExpertApplicationService adminService;

    @GetMapping
    public ResponseEntity<Page<AdminExpertApplicationListItemRes>> getList(
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) String q,
            Pageable pageable
    ) {
        return ResponseEntity.ok(adminService.getAdminList(status, q, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdminExpertApplicationDetailRes> getDetail(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.getAdminDetail(id));
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<Void> approve(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails admin
    ) {
        if (admin == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        }
        adminService.approve(id, admin.getId());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<Void> reject(
            @PathVariable Long id,
            @Valid @RequestBody RejectReq req,
            @AuthenticationPrincipal CustomUserDetails admin
    ) {
        if (admin == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        }
        adminService.reject(id, admin.getId(), req.reason());
        return ResponseEntity.noContent().build();
    }
}
