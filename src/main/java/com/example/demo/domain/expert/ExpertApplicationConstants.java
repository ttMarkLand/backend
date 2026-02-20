package com.example.demo.domain.expert;

import java.util.Set;

/**
 * 전문가 신청 옵션 상수 (프론트 expert-options.ts 등과 동기화)
 * - 수업 가능 언어: KO, EN, JA, ZH (ES 제거)
 * - 증빙 서류: 1개 이상 최대 5개
 */
public final class ExpertApplicationConstants {

    /** 수업 가능 언어 허용 코드 (한국어, 영어, 일어, 중국어) */
    public static final Set<String> ALLOWED_TEACHING_LANGUAGE_CODES = Set.of("KO", "EN", "JA", "ZH");

    /** 증빙 서류 최소 개수 */
    public static final int MIN_PROOF_ATTACHMENTS = 1;
    /** 증빙 서류 최대 개수 */
    public static final int MAX_PROOF_ATTACHMENTS = 5;

    private ExpertApplicationConstants() {}
}
