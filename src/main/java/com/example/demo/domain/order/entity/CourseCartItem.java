package com.example.demo.domain.order.entity;

import com.example.demo.base.entity.BaseTimeEntity;
import com.example.demo.domain.course.entity.Course;
import com.example.demo.domain.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@ToString(exclude = {"user", "course"})
@Entity
@Table(
        name = "course_cart_items",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_course_cart_items_user_course",
                        columnNames = {"user_id", "course_id"}
                )
        },
        indexes = {
                @Index(name = "idx_course_cart_items_user", columnList = "user_id"),
                @Index(name = "idx_course_cart_items_course", columnList = "course_id")
        }
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CourseCartItem extends BaseTimeEntity {

    // FK 컬럼(쓰기용)
    @Column(name = "user_id", nullable = false)
    private Long userId;

    // 연관관계(읽기전용)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_course_cart_items_user")
    )
    private User user;

    // FK 컬럼(쓰기용)
    @Column(name = "course_id", nullable = false)
    private Long courseId;

    // 연관관계(읽기전용)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "course_id",
            nullable = false,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_course_cart_items_course")
    )
    private Course course;

    /**
     * 정책: 강의는 1개만 구매 가능 → qty는 항상 1로 강제
     */
    @Column(name = "qty", nullable = false)
    private Integer qty = 1;

    @PrePersist
    @PreUpdate
    private void forceQtyOne() {
        this.qty = 1;
    }

    @Builder
    public CourseCartItem(Long userId, Long courseId, Integer qty) {
        this.userId = userId;
        this.courseId = courseId;
        this.qty = qty;
    }
}
