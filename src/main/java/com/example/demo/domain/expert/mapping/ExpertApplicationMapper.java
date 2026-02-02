package com.example.demo.domain.expert.mapping;

import com.example.demo.domain.expert.dto.ExpertApplicationRes;
import com.example.demo.domain.expert.entity.ExpertApplication;
import com.example.demo.domain.expert.entity.ExpertApplicationDetail;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class ExpertApplicationMapper {

    public ExpertApplicationRes toResponse(ExpertApplication app, ExpertApplicationDetail detail) {
        List<String> teachingLanguages = splitCsv(detail.getTeachingLanguages());
        List<String> teachingAreas = splitCsv(detail.getTeachingAreas());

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
