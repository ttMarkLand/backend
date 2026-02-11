package com.example.demo.domain.report.mapper;

import com.example.demo.domain.report.dto.CreateReportReq;
import com.example.demo.domain.report.dto.CreateReportRes;
import com.example.demo.domain.user.entity.UserReport;

import java.time.LocalDateTime;
import java.util.Locale;

// 신고 접수 (Create) 변환 전용 Mapper

public final class ReportMapper {

    private ReportMapper() {}

    public static UserReport toEntity(CreateReportReq req, Long reporterId, String createdIp, String userAgent, LocalDateTime now) {
        return UserReport.createForCreate(
                reporterId,
                req.postId(),
                req.targetId(),
                req.courseId(),
                trimOrNull(req.reason()),
                trimOrNull(req.reasonDetail()),
                trimOrNull(req.description()),
                Boolean.TRUE.equals(req.policyAgreed()),
                now,
                createdIp,
                userAgent
        );
    }

    public static CreateReportRes toCreateRes(UserReport saved) {
        return CreateReportRes.of(saved.getId(), saved.getCreatedAt());
    }

    // helpers
    private static String trimOrNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
