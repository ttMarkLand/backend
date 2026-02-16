package com.example.demo.domain.order.entity;

import com.example.demo.base.entity.BasePkEntity;
import com.example.demo.domain.course.entity.Course;
import com.example.demo.domain.mentoring.entity.MentoringPost;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString(exclude = {"order", "course", "mentoringPost"})
@Entity
@Table(name = "order_items")
public class OrderItem extends BasePkEntity {

    // FK 컬럼(쓰기용)
    @Column(name = "order_id", nullable = false)
    private Long orderId;

    // 연관관계(읽기전용)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "order_id",
            nullable = false,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_order_items_order")
    )
    private Order order;

    // 강의/멘토링 둘 중 하나만 채워짐 (DB CHECK로 강제)
    @Column(name = "course_id")
    private Long courseId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "course_id",
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_order_items_course")
    )
    private Course course;

    @Column(name = "mentoring_post_id")
    private Long mentoringPostId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "mentoring_post_id",
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_order_items_mentoring_post")
    )
    private MentoringPost mentoringPost;

    @Column(name = "qty", nullable = false)
    private Integer qty = 1;

    @Column(name = "unit_price", nullable = false)
    private Long unitPrice;

    @Column(name = "line_amount", nullable = false)
    private Long lineAmount;
}
