//package com.example.demo.domain.report.entity;
//

// 추후 분쟁 대응 (정책 버전 관리) 필요 시 복구하여 기능 구성 예정 (02/11 작성)

//import com.example.demo.base.entity.BaseTimeEntity;
//import jakarta.persistence.*;
//import lombok.AccessLevel;
//import lombok.Getter;
//import lombok.NoArgsConstructor;
//
//import java.time.LocalDateTime;
//
//@Getter
//@NoArgsConstructor(access = AccessLevel.PROTECTED)
//@Entity
//@Table(
//        name = "report_policy_consents",
//        uniqueConstraints = {
//                @UniqueConstraint(
//                        name = "uk_report_policy_consents_report_policy",
//                        columnNames = {"report_id", "policy_id"}
//                )
//        },
//        indexes = {
//                @Index(name = "idx_report_policy_consents_report_id", columnList = "report_id"),
//                @Index(name = "idx_report_policy_consents_policy_id", columnList = "policy_id")
//        }
//)
//public class ReportPolicyConsent extends BaseTimeEntity {
//
//    @Column(name = "report_id", nullable = false)
//    private Long reportId;
//
//    @Column(name = "policy_id", nullable = false)
//    private Long policyId;
//
//    @Column(name = "agreed", nullable = false)
//    private boolean agreed;
//
//    @Column(name = "agreed_at", nullable = false)
//    private LocalDateTime agreedAt;
//
//    private ReportPolicyConsent(Long reportId, Long policyId, LocalDateTime agreedAt) {
//        this.reportId = reportId;
//        this.policyId = policyId;
//        this.agreed = true;
//        this.agreedAt = agreedAt;
//    }
//
//    public static ReportPolicyConsent agreed(Long reportId, Long policyId, LocalDateTime agreedAt) {
//        return new ReportPolicyConsent(reportId, policyId, agreedAt);
//    }
//}
