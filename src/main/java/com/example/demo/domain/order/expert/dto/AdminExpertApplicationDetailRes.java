package com.example.demo.domain.order.expert.dto;

import com.example.demo.base.enums.Status;

import java.time.LocalDateTime;
import java.util.List;

public record AdminExpertApplicationDetailRes(
        Long id,
        Status status,
        LocalDateTime submittedAt,
        LocalDateTime reviewedAt,

        // 신청자(스냅샷)
        Long userId,
        String applicantName,
        String applicantPhoneNumber,

        // 수업 정보
        List<String> teachingLanguages,
        List<String> teachingAreas,

        // 계좌(마스킹된 값으로 내려주는 걸 권장)
        String bankCode,
        String accountNumberMasked,
        String accountHolder,

        // 동의
        Boolean agreePrivacy,
        Boolean agreeSettlement,

        // 처리 정보
        Long reviewerAdminId,
        String rejectReason,

        // 첨부 목록
        List<AdminExpertAttachmentRes> attachments
) {
}
