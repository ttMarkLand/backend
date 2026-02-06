package com.example.demo.domain.order.expert.dto;

import com.example.demo.base.enums.Status;

import java.time.LocalDateTime;
import java.util.List;

/*
 전문가 신청 응답 Dto

 - 신청 내역(상태/시간) + 상세 폼 입력값 조회용
 - teachingLanguages/teachingAreas는 API에서는 List가 자연스러움
 - DB저장은 CSV일 수 있으므로 서비스/매퍼에서 split/join 처리 권장
*/

public record ExpertApplicationRes(
        // 전문가 신청 내역 관련 (신청자 조회 용)
        Long id,
        Status status,
        LocalDateTime submittedAt,
        LocalDateTime reviewAt,
        String rejectReason,

        // 전문가 신청 폼 입력 내용 조회용
        String name,
        String phoneNumber,

        List<String> teachingLanguages,
        List<String> teachingAreas,

        String bankCode,
        String maskedAccountNumber,
        String accountHolder,
        LocalDateTime detailCreatedAt
) {
}