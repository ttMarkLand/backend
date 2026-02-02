package com.example.demo.domain.counselor.entity;

public enum AbsenceStatus {
    PENDING,    // 승인 대기 (상담사가 신청한 직후)
    APPROVED,   // 승인 완료 (관리자가 승인함 -> 실제 효력 발생)
    REJECTED    // 반려됨 (관리자가 거절함)
}
