-- 전문가 신청 증빙 서류: 1개 이상 최대 5개 (앱 레벨 검증, DB는 1:N 구조 유지)
-- 테이블 COMMENT로 비즈니스 규칙 문서화
ALTER TABLE `expert_application_att`
    COMMENT = '전문가 신청 증빙파일 (신청당 최소 1개, 최대 5개. ExpertApplicationService에서 검증)';
