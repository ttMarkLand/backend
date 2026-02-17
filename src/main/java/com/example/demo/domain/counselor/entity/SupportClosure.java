package com.example.demo.domain.counselor.entity;

import com.example.demo.base.entity.BasePkEntity;
import com.example.demo.domain.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString(exclude = {"admin"})
@Entity
@Table(
        name = "support_closure",
        indexes = {
                @Index(name = "idx_closure_range", columnList = "start_at, end_at")
        }
)
public class SupportClosure extends BasePkEntity {

    // [1] start_at -> startAt (CamelCase)
    @Column(name = "start_at", nullable = false)
    private LocalDateTime startAt;

    // [2] end_at -> endAt (CamelCase)
    @Column(name = "end_at", nullable = false)
    private LocalDateTime endAt;

    @Column(name = "reason", nullable = false, length = 100)
    private String reason;

    // [3] admin_id -> adminId (CamelCase, Nullable)
    @Column(name = "admin_id", nullable = true)
    private Long adminId;

    // [4] source -> 공휴일 등록이 자동인지, 수동인지 구분하는 Enum 컬럼
    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false)
    @ColumnDefault("'MANUAL'")
    private SupportClosureSource source;

    // [5] created_at (DB Default 추가)
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    @ColumnDefault("CURRENT_TIMESTAMP")
    private LocalDateTime createdAt;

    // [6] 연관관계 매핑 (FK 이름: fk_closure_created_by)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "admin_id",
            insertable = false, // adminId 필드가 값을 관리
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_closure_created_by") // DDL과 일치시킴
    )
    private User admin;

    // AUTO용 팩토리
    public static SupportClosure createAuto(LocalDateTime startAt, LocalDateTime endAt, String reason) {
        SupportClosure sc = new SupportClosure(); // ✅ 같은 클래스 내부라 protected 생성자 호출 가능
        sc.setStartAt(startAt);
        sc.setEndAt(endAt);
        sc.setReason(reason);
        sc.setSource(SupportClosureSource.AUTO);
        sc.setAdminId(null);
        return sc;
    }

    // MANUAL용 팩토리 (관리자 등록)
    public static SupportClosure createManual(LocalDateTime startAt, LocalDateTime endAt, String reason, Long adminId) {
        SupportClosure sc = new SupportClosure();
        sc.setStartAt(startAt);
        sc.setEndAt(endAt);
        sc.setReason(reason);
        sc.setSource(SupportClosureSource.MANUAL);
        sc.setAdminId(adminId);
        return sc;
    }

}