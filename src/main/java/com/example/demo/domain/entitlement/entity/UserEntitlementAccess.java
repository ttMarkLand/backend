package com.example.demo.domain.entitlement.entity;

import com.example.demo.base.entity.BaseTimeEntity;
import com.example.demo.domain.course.entity.Course;
import com.example.demo.domain.order.entity.OrderItem;
import com.example.demo.domain.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString(exclude = {"course", "orderItem", "user"})
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(
        name = "user_entitlement_access",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_user_entitlement_access_course_user",
                        columnNames = {"course_id", "user_id"}
                ),
                @UniqueConstraint(
                        name = "uk_user_entitlement_access_order_item",
                        columnNames = {"order_item_id"}
                )
        }
)
public class UserEntitlementAccess extends BaseTimeEntity {

    @Column(name = "course_id", nullable = false)
    private Long courseId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "course_id",
            nullable = false,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_user_entitlement_access_course")
    )
    private Course course;

    // 변경: course_order_item_id -> order_item_id
    @Column(name = "order_item_id", nullable = false, unique = true)
    private Long orderItemId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "order_item_id",
            nullable = false,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_user_entitlement_access_order_item")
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
            foreignKey = @ForeignKey(name = "fk_user_entitlement_access_user")
    )
    private User user;

    @Column(name = "granted_at", nullable = false)
    private LocalDateTime grantedAt = LocalDateTime.now();

    @Builder
    public UserEntitlementAccess(Long courseId, Long orderItemId, Long userId, LocalDateTime grantedAt) {
        this.courseId = courseId;
        this.orderItemId = orderItemId;
        this.userId = userId;
        this.grantedAt = grantedAt;
    }
}
