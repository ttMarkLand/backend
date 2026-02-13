package com.example.demo.domain.report.controller;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.report.dto.CreateReportReq;
import com.example.demo.domain.report.dto.CreateReportRes;
import com.example.demo.domain.report.service.ReportService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    @PostMapping
    public CreateReportRes create(
            @RequestBody CreateReportReq req,
            HttpServletRequest request,
            @org.springframework.security.core.annotation.AuthenticationPrincipal CustomUserDetails me
    ) {
        requireLogin(me);

        Long reporterId = me.getId();
        String createdIp = extractClientIp(request);
        String userAgent = request.getHeader("User-Agent");

        return reportService.createReport(req, reporterId, createdIp, userAgent);
    }

    private void requireLogin(CustomUserDetails me) {
        if (me == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        }
    }

    private static String extractClientIp(HttpServletRequest request) {
        // 프록시/로드밸런서 환경 고려
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            int comma = xff.indexOf(',');
            return (comma >= 0 ? xff.substring(0, comma) : xff).trim();
        }

        String xrip = request.getHeader("X-Real-IP");
        if (xrip != null && !xrip.isBlank()) return xrip.trim();

        return request.getRemoteAddr();
    }
}
