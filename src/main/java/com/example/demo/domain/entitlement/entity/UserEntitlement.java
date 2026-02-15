package com.example.demo.domain.entitlement.entity;

import com.example.demo.base.entity.BaseTimeEntity;
import com.example.demo.base.enums.Status;
import com.example.demo.domain.course.entity.Course;
import com.example.demo.domain.order.entity.OrderItem;
import com.example.demo.domain.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString(exclude = {"course", "orderItem", "user"})
@Entity
@Table(
        name = "user_entitlements",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_user_entitlements_order_item",
                        columnNames = {"order_item_id"}
                )
        }
)
public class UserEntitlement extends BaseTimeEntity {

    @Column(name = "course_id", nullable = false)
    private Long courseId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "course_id",
            nullable = false,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_user_entitlements_course")
    )
    private Course course;

    // 변경: course_order_item_id -> order_item_id
    @Column(name = "order_item_id", nullable = false)
    private Long orderItemId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "order_item_id",
            nullable = false,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_user_entitlements_order_item")
    )
    private OrderItem orderItem;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_user_entitlements_user")
    )
    private User user;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private Status status = Status.APPROVED;

    @Column(name = "revoked_at")
    private LocalDateTime revokedAt;

    @Column(name = "revoke_reason", length = 200)
    private String revokeReason;

    @Builder
    public UserEntitlement(Long courseId, Long orderItemId, Long userId, Status status) {
        this.courseId = courseId;
        this.orderItemId = orderItemId;
        this.userId = userId;
        this.status = status;
    }
}
