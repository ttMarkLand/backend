package com.example.demo.domain.course.entity;

import com.example.demo.base.entity.BaseAttEntity;
import com.example.demo.base.enums.AttPurpose;
import com.example.demo.base.enums.StorageProvider;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@ToString(exclude="coursesCurriculum")
@NoArgsConstructor(access = AccessLevel.PROTECTED) // JPA 기본 생성자
@Entity
@Table(name = "course_att")
/*  */
public class CourseAtt extends BaseAttEntity {
//    변수명	                            내용	                    규격	        제약조건
//    id	                            테이블 PK	            BIGINT	    PK
//    courses_curriculum_id	            강의 회차 FK              BIGINT	    FK
//    storage_provider	                스토리지명 (현재 S3)	    VARCHAR	    NOT NULL
//    s3_key	                        S3 키(객체 식별을 위한 키)	VARCHAR 	NOT NULL
//    content_type	                    컨텐츠타입	            VARCHAR 	NOT NULL
//    file_size_bytes	                파일 사이즈	            BIGINT  	NOT NULL
//    checksum	                        해쉬나 태그	            VARCHAR	    NOT NULL
//    created_at	                    등록 날짜	            DATETIME	NOT NULL DEFAULT CURRENT_TIMESTAMP

    @Column(name = "course_id", nullable = false)
    private Long courseId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "course_id",
            nullable = false,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_course_att_course")
    )
    private Course course;

    // FK 컬럼(쓰기용)
    @Column(name = "courses_curriculum_id")
    private Long coursesCurriculumId;

    // 연관관계(읽기전용)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "courses_curriculum_id",
            nullable = false,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_course_att_courses_curriculum")
    )
    private CoursesCurriculum coursesCurriculum;

    @Enumerated(EnumType.STRING)
    @Column(name = "att_purpose", length = 50, nullable = false)
    private AttPurpose attPurpose = AttPurpose.UNKNOWN;

    @Column(name = "duration_sec")
    private Integer durationSec;

    @Builder
    private CourseAtt(
            Long coursesCurriculumId,
            StorageProvider storageProvider,
            String originalFileName,
            String s3Key,
            String contentType,
            Long fileSizeBytes,
            String checksum,
            AttPurpose attPurpose,
            Long courseId,
            Integer durationSec
    ) {
        this.coursesCurriculumId = coursesCurriculumId;

        this.setStorageProvider(storageProvider);
        this.setOriginalFileName(originalFileName);
        this.setS3Key(s3Key);
        this.setContentType(contentType);
        this.setFileSizeBytes(fileSizeBytes);
        this.setChecksum(checksum);
        this.setAttPurpose(attPurpose);
        this.setCourseId(courseId);

        this.durationSec = durationSec;
    }
}

