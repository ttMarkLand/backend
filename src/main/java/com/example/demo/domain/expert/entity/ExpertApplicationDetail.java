package com.example.demo.domain.expert.entity;

import com.example.demo.domain.expert.entity.ExpertApplication;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PUBLIC)
@ToString(exclude = {"expertApplication"})
@Entity
@Table(name = "expert_application_detail")
/* 전문가 신청 폼 스냅샷 (expert_application_detail)
 *
 * [설명]
 * - expert_applications(마스터 신청 레코드) 1건당 detail(전문가 폼 신청) 1건(공유 PK) 구조
 * - 마스터: 신청 흐름(상태/제출/처리), detail: 신청 당시 입력값(폼 스냅샷)
 *
 * [PK/FK]
 * - expert_application_id : PK 이면서 FK (expert_applications.id)
 *
 * [주의]
 * - accountNumber는 DB 저장은 가능하나, 응답은 반드시 마스킹 처리(원문 반환 금지)
 */
public class ExpertApplicationDetail {
// 변수명                 내용                 규격            제약조건
// expert_application_id  전문가신청 ID        BIGINT          PK, FK NOT NULL
// name                  이름                  VARCHAR(100)     NOT NULL
// phone_number          전화번호              VARCHAR(20)      NOT NULL
// bank_code             은행코드              VARCHAR(30)      NOT NULL
// account_number        계좌번호              VARCHAR(30)      NOT NULL
// account_holder        예금주명              VARCHAR(100)     NOT NULL
// agree_privacy         개인정보 동의         TINYINT(1)       NOT NULL
// agree_settlement      정산정보 동의         TINYINT(1)       NOT NULL
// created_at            생성일시              DATETIME(6)      NOT NULL DEFAULT CURRENT_TIMESTAMP(6)

    // PK(FK) 컬럼(쓰기용)
    @Id
    @Column(name = "expert_application_id", nullable = false)
    private Long expertApplicationId;

    // 연관관계(읽기 전용) - PK/FK 공유
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "expert_application_id",
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_expert_application_detail_application")
    )
    private ExpertApplication expertApplication;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "phone_number", nullable = false, length = 20)
    private String phoneNumber;

    @Column(name = "bank_code", nullable = false, length = 30)
    private String bankCode;

    @Column(name = "account_number", nullable = false, length = 30)
    private String accountNumber;

    @Column(name = "account_holder", nullable = false, length = 100)
    private String accountHolder;

    @Column(name = "agree_privacy", nullable = false)
    private boolean agreePrivacy;

    @Column(name = "agree_settlement", nullable = false)
    private boolean agreeSettlement;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "teaching_languages", nullable = false, length = 255)
    private String teachingLanguages;

    @Column(name = "teaching_areas", nullable = false, length = 255)
    private String teachingAreas;
}
