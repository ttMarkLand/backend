package com.example.demo.base.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum RefundPurpose {
    // ==========================================
    // 1. 단순 변심 및 고객 실수 (가장 빈도 높음)
    // ==========================================
    MIND_CHANGE("단순 변심"),
    MISTAKE_PURCHASE("실수로 결제함 / 중복 결제"),

    // ==========================================
    // 2. 강의(Course) 관련 사유
    // ==========================================
    UNSATISFIED_CONTENT("강의 내용이 기대와 다름 / 불만족"),
    SYSTEM_ERROR("영상 재생 오류 / 시스템 문제"),

    // ==========================================
    // 3. 멘토링(Mentoring) 관련 사유
    // ==========================================
    SCHEDULE_ISSUE("개인 사정으로 인한 일정 취소"),
    MENTOR_NO_SHOW("멘토의 불참 / 연락 두절"),
    UNSATISFIED_MENTORING("멘토링 진행 품질 불만족"),

    // ==========================================
    // 4. 기타
    // ==========================================
    ETC("기타 (상세 사유 입력)");

    private final String description;
}
