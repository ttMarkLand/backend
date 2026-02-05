package com.example.demo.domain.course.entity;

import com.example.demo.base.entity.BaseRequestTimeEntity;
import com.example.demo.domain.user.entity.User;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString(exclude="course")
@Entity
@Table(name = "course_requests")
/* 강의 등록 신청내역 */
public class CourseRequest extends BaseRequestTimeEntity {
//    변수명	        내용	        규격	        제약조건
//    id	        테이블 PK	BIGINT	    PK
//    course_id	    강의 FK	    BIGINT	    FK
//    price	        가격	        BIGINT	    NOT NULL
//    description	설명	        VARCHAR 	NOT NULL
//    status        상태         ENUM        NOT NULL DEFAULT PENDING
//    submitted_at	신청시간	    DATETIME	NOT NULL DEFAULT CURRENT_TIMESTAMP
//    reviewed_at	처리시간	    DATETIME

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
            foreignKey = @ForeignKey(name = "fk_course_request_course")
    )
    private Course course;


    @Column(name = "price", nullable = false)
    private Long price;

    @Column(name = "reason",length = 300)
    private String reason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "processed_by", insertable = false, updatable = false)
    private User processedBy;

    /** 요청자 */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /** 처리자 (처리 전 = NULL) */
    @Column(name = "processed_by")
    private Long processedBy_id;


    @Builder
    public CourseRequest(Long courseId, Course course, Long price, String reason, User user, User processedBy, Long userId, Long processedBy_id) {
        this.courseId = courseId;
        this.course = course;
        this.price = price;
        this.reason = reason;
        this.user = user;
        this.processedBy = processedBy;
        this.userId = userId;
        this.processedBy_id = processedBy_id;
    }
}
