package com.example.demo.domain.order.controller;

import com.example.demo.base.enums.Status;
import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.payment.dto.RefundAdminRes;
import com.example.demo.domain.payment.entity.Refund;
import com.example.demo.domain.payment.repository.RefundRepository;
import com.example.demo.domain.payment.service.AdminRefundService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/refunds")
// @PreAuthorize("hasRole('ADMIN')") // 실제 어드민 권한 체크 어노테이션 적용 필요
public class AdminRefundController {

    private final AdminRefundService adminRefundService;
    private final RefundRepository refundRepository; // 단순 조회를 위해 Controller에서 바로 사용하거나 QueryService 분리

    // 1. 대기 중인 환불 요청 목록 조회
    @GetMapping("/pending")
    public ResponseEntity<Page<RefundAdminRes>> getPendingRefunds(Pageable pageable) {
        // 1. 엔티티 페이지 조회
        Page<Refund> pendingRefunds = refundRepository.findByStatus(Status.PENDING, pageable);

        // 2. DTO 페이지로 변환 (프론트엔드 구조와 1:1 매칭)
        Page<RefundAdminRes> response = adminRefundService.ToDto(pendingRefunds);
        return ResponseEntity.ok(response);
    }

    // 2. 환불 승인
    @PostMapping("/{refundId}/approve")
    public ResponseEntity<Void> approveRefund(
            @PathVariable Long refundId,
            @AuthenticationPrincipal CustomUserDetails admin
    ) {
        adminRefundService.approveRefund(refundId, admin.getId());
        return ResponseEntity.noContent().build();
    }

    // 3. 환불 반려
    @PostMapping("/{refundId}/reject")
    public ResponseEntity<Void> rejectRefund(
            @PathVariable Long refundId,
            @RequestBody Map<String, String> body, // {"rejectReason": "수강 진도율 50% 초과로 환불 불가"}
            @AuthenticationPrincipal CustomUserDetails admin
    ) {
        String rejectReason = body.getOrDefault("rejectReason", "사유 없음");
        adminRefundService.rejectRefund(refundId, rejectReason, admin.getId());
        return ResponseEntity.noContent().build();
    }
}