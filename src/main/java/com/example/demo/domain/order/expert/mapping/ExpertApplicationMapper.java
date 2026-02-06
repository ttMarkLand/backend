package com.example.demo.domain.order.expert.mapping;

import com.example.demo.domain.order.expert.dto.ExpertApplicationRes;
import com.example.demo.domain.order.expert.entity.ExpertApplication;
import com.example.demo.domain.order.expert.entity.ExpertApplicationDetail;
import com.example.demo.domain.order.expert.service.ExpertApplicationTeachingMappingService;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class ExpertApplicationMapper {

    // ✅ 추가: teachingLanguages/Areas 매핑 테이블 조회용
    private final ExpertApplicationTeachingMappingService teachingMappingService;

    // ✅ 추가: 생성자 주입
    public ExpertApplicationMapper(ExpertApplicationTeachingMappingService teachingMappingService) {
        this.teachingMappingService = teachingMappingService;
    }

    public ExpertApplicationRes toResponse(ExpertApplication app, ExpertApplicationDetail detail) {
        Long appId = app.getId();

        // ✅ 1순위: 매핑 테이블 조회
        // ✅ 2순위: (기존 데이터 호환) CSV 컬럼 fallback
        List<String> teachingLanguages = teachingMappingService.getTeachingLanguageCodes(appId);
        if (teachingLanguages.isEmpty()) {
            teachingLanguages = splitCsv(detail.getTeachingLanguages());
        }

        List<String> teachingAreas = teachingMappingService.getTeachingAreaCodes(appId);
        if (teachingAreas.isEmpty()) {
            teachingAreas = splitCsv(detail.getTeachingAreas());
        }

        return new ExpertApplicationRes(
                app.getId(),
                app.getStatus(),
                app.getSubmittedAt(),
                app.getReviewedAt(),
                app.getRejectReason(),

                detail.getName(),
                detail.getPhoneNumber(),

                teachingLanguages,
                teachingAreas,

                detail.getBankCode(),
                maskAccountNumber(detail.getAccountNumber()),
                detail.getAccountHolder(),
                detail.getCreatedAt()
        );
    }

    private List<String> splitCsv(String csv) {
        if (csv == null || csv.isBlank()) return Collections.emptyList();
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(v -> !v.isBlank())
                .collect(Collectors.toList());
    }

    // 예시 마스킹(원문 반환 금지)
    private String maskAccountNumber(String raw) {
        if (raw == null || raw.isBlank()) return "";
        String digits = raw.replaceAll("[^0-9]", "");
        if (digits.length() <= 4) return "****";
        return "****-****-" + digits.substring(digits.length() - 4);
    }
}
