package com.example.demo.domain.expert.dto;

import com.example.demo.base.enums.Status;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class ExpertApplicationResponse {
    // 전문가 신청 내역 관련 (신청자 조회 용)
    private final Long id;
    private final Status status;
    private final LocalDateTime submittedAt;
    private final LocalDateTime reviewedAt;
    private final String rejectReason;

    // 전문가 신청 폼 입력 내용 조회용
    private final String name;
    private final String phoneNumber;
    private final String bankCode;
    private final String maskedAccountNumber;
    private final String accountHolder;
    private final LocalDateTime detailCreatedAt;
}
