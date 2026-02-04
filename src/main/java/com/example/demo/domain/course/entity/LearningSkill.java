package com.example.demo.domain.course.entity;

import com.example.demo.base.entity.BasePkEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "learning_skills",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_learning_skills_course_skill",
                        columnNames = {"course_id", "skill"}
                )
        },
        indexes = {
                @Index(name = "idx_learning_skills_course", columnList = "course_id")
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class LearningSkill extends BasePkEntity {

    @Column(name = "course_id", nullable = false)
    private Long courseId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "course_id",
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT)
    )
    private Course course;

    @Column(name = "skill", nullable = false, length = 30)
    private String skill;


    @Builder
    private LearningSkill(Long courseId, String skill) {
        this.courseId = courseId;
        this.skill = skill;
    }

}
