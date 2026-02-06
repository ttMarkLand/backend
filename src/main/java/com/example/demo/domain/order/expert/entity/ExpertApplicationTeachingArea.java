package com.example.demo.domain.order.expert.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "expert_application_teaching_area",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_expert_app_area",
                        columnNames = {"expert_application_id", "area_code"}
                )
        },
        indexes = {
                @Index(name = "idx_expert_app_area_app", columnList = "expert_application_id"),
                @Index(name = "idx_expert_app_area_code", columnList = "area_code")
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ExpertApplicationTeachingArea {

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

    @Column(name = "area_code", nullable = false, length = 50)
    private String areaCode;

    /**
     * DB DEFAULT CURRENT_TIMESTAMP를 그대로 활용.
     * - insert 시 JPA가 값을 안 넣고, 조회 시점에만 읽도록 insertable/updatable false.
     */
    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public ExpertApplicationTeachingArea(Long expertApplicationId, String areaCode) {
        this.expertApplicationId = expertApplicationId;
        this.areaCode = areaCode;
    }

    public static ExpertApplicationTeachingArea of(Long expertApplicationId, String areaCode) {
        return new ExpertApplicationTeachingArea(expertApplicationId, areaCode);
    }
}
