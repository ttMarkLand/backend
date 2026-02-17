package com.example.demo.domain.course.entity;

import com.example.demo.base.entity.BaseTimeEntity;
import com.example.demo.domain.user.entity.User;
import com.example.demo.base.enums.LanguageCode;
import com.example.demo.base.enums.Status;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@ToString(exclude = "user")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "courses")
public class Course extends BaseTimeEntity {

    @Column(name = "course_name", nullable = false, length = 100)
    private String courseName;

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
            foreignKey = @ForeignKey(name = "fk_course_user")
    )
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private Status status = Status.PENDING;

    @Column(name = "price", nullable = false)
    private Long price;

    @Enumerated(EnumType.STRING)
    @Column(name = "language_code", nullable = false, length = 3)
    private LanguageCode languageCode;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "total_units_count", nullable = false)
    private Integer totalUnitsCount = 0;

    @Builder
    private Course(String courseName,
                   Long userId,
                   Status status,
                   Long price,
                   LanguageCode languageCode,
                   String description,
                   Integer totalUnitsCount
    ) {

        this.courseName = courseName;
        this.userId = userId;
        this.status = (status == null) ? Status.PENDING : status; // 기본값 보장
        this.price = price;
        this.languageCode = languageCode;
        this.description = description;
        this.totalUnitsCount = (totalUnitsCount == null) ? 0 : totalUnitsCount;
    }
}
