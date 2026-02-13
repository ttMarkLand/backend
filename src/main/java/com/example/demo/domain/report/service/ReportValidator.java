package com.example.demo.domain.report.service;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.report.dto.CreateReportReq;

import java.util.Locale;
import java.util.Set;

public final class ReportValidator {

    private ReportValidator() {}

    // 허용되는 targetType (프론트/백 통일)
    private static final Set<String> ALLOWED_TARGET_TYPES = Set.of("USER", "POST", "COURSE");

    // description 길이 정책
    private static final int DESCRIPTION_MIN = 5;
    private static final int DESCRIPTION_MAX = 500;

    // reason / reasondetail 길이
    private static final int REASON_MAX = 20;
    private static final int REASON_DETAIL_MAX = 50;

    public static void validateCreate(CreateReportReq req) {
        if (req == null) throw bad("요청 바디가 비어있습니다.");

        // 1. targetType 검증
        String targetType = normalizeUpper(req.targetType());
        if (targetType == null) throw bad("targetType은 필수입니다. (USER|POST|COURSE)");
        if (!ALLOWED_TARGET_TYPES.contains(targetType)) {
            throw bad("targetType이 올바르지 않습니다. (USER|POST|COURSE): " + req.targetType());
        }

        // 2. targetId/postId/courseId 규칙 검증
        Long targetId = req.targetId();
        Long postId = req.postId();
        Long courseId = req.courseId();

        // 타입별 필수값 확인
        if (targetType.equals("USER") && isNullOrNonPositive(targetId)) {
            throw bad ("USER 신고는 targetId가 필수입니다.");
        }
        if (targetType.equals("POST") && isNullOrNonPositive(postId)) {
            throw bad ("POST 신고는 postId가 필수입니다.");
        }
        if (targetType.equals("COURSE") && isNullOrNonPositive(courseId)) {
            throw bad ("COURSE 신고는 courseId가 필수입니다.");
        }

        // 정확히 1개만 존재해야 함 (DB @Check는 at least one 이지만, 서비스에서 더 엄격히 막는 게 안전)
        int nonNullCount = (targetId != null ? 1 : 0) + (postId != null ? 1 : 0) + (courseId != null ? 1 : 0);
        if (nonNullCount != 1) {
            throw bad("targetId/postId/courseId 중 정확히 1개만 입력해야 합니다.");
        }

        // 3. reason 검증
        String reason = normalizeTrim(req.reason());
        if (reason == null) throw bad("reason은 필수입니다");
        if (reason.length() > REASON_MAX) throw bad("reason 길이는 최대 " + REASON_MAX + "자 입니다.");

        // 4. reasonDetail 검증
        String reasonDetail = normalizeTrim(req.reasonDetail());
        if (reasonDetail != null && reasonDetail.length() > REASON_DETAIL_MAX) throw bad("reasonDetail 길이는 최대 " + REASON_DETAIL_MAX + "자 입니다.");

        // 5. description 검증
        String description = normalizeTrim(req.description());
        if (description == null) throw bad("description은 필수입니다.");
        if (description.length() < DESCRIPTION_MIN || description.length() > DESCRIPTION_MAX) {
            throw bad("description 길이는 " + DESCRIPTION_MIN + "~" + DESCRIPTION_MAX + "자여야 합니다.");
        }

        // 6. policyAgreed 검증
        Boolean policyAgreed = req.policyAgreed();
        if (policyAgreed == null || !policyAgreed) {
            throw bad("정책 동의(policyAgreed)는 필수입니다.");
        }
    }

    // helpers
    private static String normalizeUpper(String s) {
        if (s == null) return null;
        String t = s.trim();
        if (t.isEmpty()) return null;
        return t.toUpperCase(Locale.ROOT);
    }

    private static String normalizeTrim(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    private static boolean isNullOrNonPositive(Long v) {
        return v == null || v <= 0;
    }

    private static BusinessException bad(String msg) {
        return new BusinessException(ErrorCode.BAD_REQUEST, msg);
    }
}
