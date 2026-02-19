package com.example.demo.domain.course.entity;

import com.example.demo.base.entity.BaseTimeEntity;
import com.example.demo.domain.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@ToString(exclude = {"user", "course"})
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(
        name = "course_wishlist",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_course_wishlist_user_course",
                        columnNames = {"user_id", "course_id"}
                )
        },
        indexes = {
                @Index(name = "idx_course_wishlist_user", columnList = "user_id"),
                @Index(name = "idx_course_wishlist_course", columnList = "course_id")
        }
)
public class CourseWishlist extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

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
            foreignKey = @ForeignKey(name = "fk_course_wishlist_user")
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
            foreignKey = @ForeignKey(name = "fk_course_wishlist_course")
    )
    private Course course;

    @Builder
    public CourseWishlist(Long userId, Long courseId) {
        this.userId = userId;
        this.courseId = courseId;
    }
}
