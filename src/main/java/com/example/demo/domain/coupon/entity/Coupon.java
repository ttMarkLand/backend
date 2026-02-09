package com.example.demo.domain.coupon.entity;

import com.example.demo.base.entity.BaseTimeEntity;
import com.example.demo.domain.course.entity.Course;
import com.example.demo.domain.user.entity.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString
@Entity
@Table(name = "coupon")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
/* 쿠폰 목록 */
public class Coupon extends BaseTimeEntity {
//    변수명	            내용	        규격	        제약조건
//    id	            테이블 PK	BIGINT	    PK
//    coupon_name	    쿠폰명	    VARCHAR	    NOT NULL, UNIQUE
//    discount	        할인율	    INT	    NOT NULL
//    expiration_date	유효 기간	DATETIME	NOT NULL


    @Column(name = "coupon_name", nullable = false, unique = true)
    private String couponName;

    @Column(name = "discount", nullable = false)
    @Min(1)
    @Max(100)
    private Integer discount;

    @Column(name = "expiration_date", nullable = false)
    private LocalDateTime expirationDate;

    @Column(name = "start_date", nullable = false)
    private LocalDateTime startDate;

    @Column(name = "course_id", nullable = true)
    private Long courseId;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(
            name = "course_id",
            nullable = true,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_coupons_course")
    )
    private Course course;

    // FK 컬럼(쓰기용)
    @Column(name = "create_by", nullable = false)
    private Long createBy;

    // 연관관계(읽기전용)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "create_by",
            nullable = false,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_coupon_create_by")
    )
    private User createdByUser;


    @Builder
    public Coupon(String couponName, Integer discount, LocalDateTime expirationDate, LocalDateTime startDate, Long courseId, Long createBy) {
        this.couponName = couponName;
        this.discount = discount;
        this.expirationDate = expirationDate;
        this.startDate = startDate;
        this.courseId = courseId;
        this.createBy = createBy;
    }
}
