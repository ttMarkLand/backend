package com.example.demo.domain.user.entity;

import com.example.demo.base.entity.BasePkEntity;
import com.example.demo.domain.board.entity.Post;
// TODO: 프로젝트의 Course 엔티티 경로로 수정하세요. (DDL: courses 테이블 참조)
import com.example.demo.domain.course.entity.Course;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString(exclude = {"reporter", "post", "target", "course"})
@Entity
@Table(
        name = "user_reports",
        uniqueConstraints = {
                // [추가] DDL: UNIQUE KEY uq_user_reports_dedupe_key (dedupe_key)
                @UniqueConstraint(name = "uq_user_reports_dedupe_key", columnNames = {"dedupe_key"})
        },
        indexes = {
                @Index(name = "idx_user_reports_reporter_id", columnList = "reporter_id"),
                @Index(name = "idx_user_reports_target_id", columnList = "target_id"),
                @Index(name = "idx_user_reports_post_id", columnList = "post_id"),
                @Index(name = "idx_user_reports_created_at", columnList = "created_at"),

                // [추가] DDL에 존재하는 인덱스 동기화
                @Index(name = "idx_user_reports_status_created_at", columnList = "status, created_at"),
                @Index(name = "idx_user_reports_course_id", columnList = "course_id"),
                @Index(name = "idx_user_reports_reason", columnList = "reason"),
                @Index(name = "idx_user_reports_reason_detail", columnList = "reason_detail"),
                @Index(name = "idx_user_reports_handled_by", columnList = "handled_by_admin_id"),
                @Index(name = "idx_user_reports_handled_at", columnList = "handled_at")
        }
)
// [핵심] DB 레벨의 CHECK 제약조건 추가
@Check(name = "ck_user_reports_target_at_least_one", constraints = "post_id IS NOT NULL OR target_id IS NOT NULL OR course_id IS NOT NULL")
public class UserReport extends BasePkEntity {

    // [1] reporter_id -> reporterId (CamelCase)
    @Column(name = "reporter_id", nullable = false)
    private Long reporterId;

    // [2] post_id -> postId (Nullable)
    @Column(name = "post_id")
    private Long postId;

    // [추가] course_id -> courseId (Nullable)  // 강의 신고 지원
    @Column(name = "course_id")
    private Long courseId;

    // [3] target_id -> targetId (Nullable)
    @Column(name = "target_id")
    private Long targetId;

    @Column(name = "reason", nullable = false, length = 20)
    private String reason;

    // [추가] reason_detail (Nullable)
    @Column(name = "reason_detail", length = 50)
    private String reasonDetail;

    @Column(name = "description", nullable = false, length = 500)
    private String description;

    // [추가] policy_agreed / policy_agreed_at
    @Column(name = "policy_agreed", nullable = false)
    @ColumnDefault("0")
    private boolean policyAgreed;

    @Column(name = "policy_agreed_at")
    private LocalDateTime policyAgreedAt;

    // [추가] status (default: PENDING)
    @Column(name = "status", nullable = false, length = 20)
    @ColumnDefault("'PENDING'")
    private String status;

    // [추가] handled_by_admin_id / handled_at / admin_memo
    @Column(name = "handled_by_admin_id")
    private Long handledByAdminId;

    @Column(name = "handled_at")
    private LocalDateTime handledAt;

    @Lob
    @Column(name = "admin_memo", columnDefinition = "TEXT")
    private String adminMemo;

    // [추가] action_type / action_ref_id
    @Column(name = "action_type", length = 30)
    private String actionType;

    @Column(name = "action_ref_id")
    private Long actionRefId;

    // [추가] dedupe_key / created_ip / user_agent
    @Column(name = "dedupe_key", length = 120)
    private String dedupeKey;

    @Column(name = "created_ip", length = 45)
    private String createdIp;

    @Column(name = "user_agent", length = 255)
    private String userAgent;

    // [4] created_at: Default CURRENT_TIMESTAMP
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    @ColumnDefault("CURRENT_TIMESTAMP(6)")
    private LocalDateTime createdAt;

    // ==========================================
    // [연관관계 매핑]
    // ==========================================

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "reporter_id",
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_user_reports_reporter") // DDL과 동일
    )
    private User reporter;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "post_id",
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_user_reports_post") // DDL과 동일 (ON DELETE SET NULL)
    )
    private Post post;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "target_id",
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_user_reports_target") // DDL과 동일 (ON DELETE SET NULL)
    )
    private User target;

    // [추가] course 연관관계 (DDL: fk_user_reports_course FOREIGN KEY (course_id) REFERENCES courses(id))
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "course_id",
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_user_reports_course") // DDL과 동일
    )
    private Course course;

    public static UserReport createForCreate(
            Long reporterId,
            Long postId,
            Long targetId,
            Long courseId,
            String reason,
            String reasonDetail,
            String description,
            boolean policyAgreed,
            LocalDateTime policyAgreedAt,
            String createdIp,
            String userAgent
    ) {
        UserReport e = new UserReport(); // ✅ 같은 클래스 내부라 protected 생성자 호출 가능

        e.setReporterId(reporterId);
        e.setPostId(postId);
        e.setTargetId(targetId);
        e.setCourseId(courseId);

        e.setReason(reason);
        e.setReasonDetail(reasonDetail);
        e.setDescription(description);

        e.setPolicyAgreed(policyAgreed);
        e.setPolicyAgreedAt(policyAgreedAt);

        e.setCreatedIp(createdIp);
        e.setUserAgent(userAgent);

        e.setStatus("PENDING"); // 초기 상태 고정
        return e;
    }
}
