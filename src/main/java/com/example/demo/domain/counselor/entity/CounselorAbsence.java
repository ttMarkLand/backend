package com.example.demo.domain.counselor.entity;

import com.example.demo.base.entity.BaseTimeEntity;
import com.example.demo.domain.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString(exclude = {"counselorProfile", "createdByUser"})
@Entity
@Builder // [1] 빌더 패턴 활성화
@AllArgsConstructor // [2] 빌더가 사용할 전체 생성자 자동 생성
@Table(
        name = "counselor_absence",
        indexes = {
                @Index(name = "idx_absence_counselor_range", columnList = "counselor_id, start_at, end_at")
        }
)
// [핵심] 상속받은 필드들의 컬럼 속성 재정의 (DDL 강제 맞춤)
@AttributeOverrides({
        // BasePkEntity의 id -> DDL과 일치 (변경 없음, 명시적 확인)
        @AttributeOverride(name = "id", column = @Column(name = "id")),

        // BaseTimeEntity의 createdAt -> DEFAULT CURRENT_TIMESTAMP 추가
        @AttributeOverride(name = "createdAt", column = @Column(name = "created_at", nullable = false, updatable = false, columnDefinition = "DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP")),

        // BaseTimeEntity의 updatedAt -> ON UPDATE CURRENT_TIMESTAMP 추가
        @AttributeOverride(name = "updatedAt", column = @Column(name = "updated_at", nullable = false, columnDefinition = "DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP"))
})
public class CounselorAbsence extends BaseTimeEntity {

    // [1] FK용 컬럼 직접 매핑 (CamelCase 변수명)
    @Column(name = "counselor_id", nullable = false)
    private Long counselorId;

    @Column(name = "start_at", nullable = false)
    private LocalDateTime startAt;

    @Column(name = "end_at", nullable = true) // NULL 가능 (무기한)
    private LocalDateTime endAt;

    @Column(name = "reason", nullable = false, length = 200)
    private String reason;

    // [추가] 승인 상태 (PENDING, APPROVED, REJECTED)
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @ColumnDefault("'PENDING'") // DB Default
    @Builder.Default            // Builder 사용 시 Default 적용
    private AbsenceStatus status = AbsenceStatus.PENDING;

    // [추가] 승인한 관리자 ID (기존 createdBy와 분리)
    // createdBy는 "신청한 사람(상담사)"이 되고, adminId는 "승인한 사람(관리자)"이 됨.
    @Column(name = "admin_id", nullable = true)
    private Long adminId;

    // [추가] 반려 사유 (관리자가 거절했을 때 이유 작성)
    @Column(name = "reject_reason", length = 255)
    private String rejectReason;



}