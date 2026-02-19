package com.example.demo.domain.user.controller;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.user.dto.AdminUserReportDetailRes;
import com.example.demo.domain.user.dto.AdminUserReportHandleReq;
import com.example.demo.domain.user.dto.AdminUserReportListItemRes;
import com.example.demo.domain.user.dto.AdminUserReportSearchCond;
import com.example.demo.domain.user.service.AdminUserReportService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users/reports")
public class AdminUserReportController {

    private final AdminUserReportService adminUserReportService;

    public AdminUserReportController(AdminUserReportService adminUserReportService) {
        this.adminUserReportService = adminUserReportService;
    }

    @GetMapping
    public ResponseEntity<Page<AdminUserReportListItemRes>> getReports(
            @ModelAttribute AdminUserReportSearchCond cond,
            @PageableDefault(size = 20) Pageable pageable,
            @org.springframework.security.core.annotation.AuthenticationPrincipal CustomUserDetails me
    ) {
        requireLogin(me);
        return ResponseEntity.ok(adminUserReportService.getReports(cond, pageable));
    }

    @GetMapping("/{reportId}")
    public ResponseEntity<AdminUserReportDetailRes> getReportDetail(
            @PathVariable Long reportId,
            @org.springframework.security.core.annotation.AuthenticationPrincipal CustomUserDetails me
    ) {
        requireLogin(me);
        return ResponseEntity.ok(adminUserReportService.getReportDetail(reportId));
    }

    @PatchMapping("/{reportId}")
    public ResponseEntity<Void> handleReport(
            @PathVariable Long reportId,
            @RequestBody AdminUserReportHandleReq req,
            @org.springframework.security.core.annotation.AuthenticationPrincipal CustomUserDetails me
    ) {
        requireLogin(me);
        adminUserReportService.handleReport(reportId, req, me.getId());
        return ResponseEntity.noContent().build();
    }

    private void requireLogin(CustomUserDetails me) {
        if (me == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        }
    }
}
