package com.example.demo.domain.order.expert.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AccessLevel;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "expert_application_teaching_language",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_expert_app_lang",
                        columnNames = {"expert_application_id", "language_code"}
                )
        },
        indexes = {
                @Index(name = "idx_expert_app_lang_app", columnList = "expert_application_id"),
                @Index(name = "idx_expert_app_lang_code", columnList = "language_code")
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ExpertApplicationTeachingLanguage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * ExpertApplication의 PK를 그대로 들고 있는 FK
     * - 여기서는 연관관계를 강하게 걸지 않고(지연로딩/순환참조/편의) ID만 들고 간다.
     * - 필요하면 추후 @ManyToOne(fetch=LAZY)로 확장 가능.
     */
    @Column(name = "expert_application_id", nullable = false)
    private Long expertApplicationId;

    @Column(name = "language_code", nullable = false, length = 50)
    private String languageCode;

    /**
     * DB DEFAULT CURRENT_TIMESTAMP를 그대로 활용.
     * - insert 시 JPA가 값을 안 넣고, 조회 시점에만 읽도록 insertable/updatable false.
     */
    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public ExpertApplicationTeachingLanguage(Long expertApplicationId, String languageCode) {
        this.expertApplicationId = expertApplicationId;
        this.languageCode = languageCode;
    }

    public static ExpertApplicationTeachingLanguage of(Long expertApplicationId, String languageCode) {
        return new ExpertApplicationTeachingLanguage(expertApplicationId, languageCode);
    }
}
