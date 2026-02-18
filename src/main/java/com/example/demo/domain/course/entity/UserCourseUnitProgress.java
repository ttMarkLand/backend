package com.example.demo.domain.course.entity;

import com.example.demo.base.entity.BaseTimeEntity;
import com.example.demo.domain.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString(exclude = {"user", "course", "courseUnit"})
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(
        name = "user_course_unit_progress",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_user_course_unit_progress_user_unit",
                        columnNames = {"user_id", "course_unit_id"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_user_course_unit_progress_user_course",
                        columnList = "user_id, course_id"
                ),
                @Index(
                        name = "idx_user_course_unit_progress_user_course_completed",
                        columnList = "user_id, course_id, is_completed"
                ),
                @Index(
                        name = "idx_user_course_unit_progress_course",
                        columnList = "course_id"
                ),
                @Index(
                        name = "idx_user_course_unit_progress_course_unit",
                        columnList = "course_unit_id"
                )
        }
)
public class UserCourseUnitProgress extends BaseTimeEntity {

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
            foreignKey = @ForeignKey(name = "fk_user_course_unit_progress_user")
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
            foreignKey = @ForeignKey(name = "fk_user_course_unit_progress_course")
    )
    private Course course;

    // FK 컬럼(쓰기용) - courses_curriculum.id 참조
    @Column(name = "course_unit_id", nullable = false)
    private Long courseUnitId;

    // 연관관계(읽기전용)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "course_unit_id",
            nullable = false,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_user_course_unit_progress_course_unit")
    )
    private CoursesCurriculum courseUnit;

    @Column(name = "duration_sec", nullable = false)
    private int durationSec;

    @Column(name = "chunk_size_sec", nullable = false)
    private int chunkSizeSec = 10;

    @Lob
    @Column(name = "watched_chunks", columnDefinition = "BLOB")
    private byte[] watchedChunks;

    @Column(name = "watched_chunk_count", nullable = false)
    private int watchedChunkCount = 0;

    @Column(name = "last_position_sec", nullable = false)
    private int lastPositionSec = 0;

    @Column(name = "last_accessed_at")
    private LocalDateTime lastAccessedAt;

    // 컬럼명은 is_completed지만 필드명은 completed로 두는 게 lombok getter/setter가 깔끔함
    @Column(name = "is_completed", nullable = false)
    private boolean completed = false;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "last_seen_sec", nullable = false)
    private int lastSeenSec = 0;

    @Column(name = "last_client_epoch_ms")
    private Long lastClientEpochMs;

    @Builder
    private UserCourseUnitProgress(
            Long userId,
            Long courseId,
            Long courseUnitId,
            int durationSec,
            Integer chunkSizeSec,
            byte[] watchedChunks,
            Integer watchedChunkCount,
            Integer lastPositionSec,
            LocalDateTime lastAccessedAt,
            Boolean completed,
            LocalDateTime completedAt,
            int lastSeenSec,
            Long lastClientEpochMs

    ) {
        this.userId = userId;
        this.courseId = courseId;
        this.courseUnitId = courseUnitId;
        this.durationSec = durationSec;

        if (chunkSizeSec != null) this.chunkSizeSec = chunkSizeSec;
        this.watchedChunks = watchedChunks;
        if (watchedChunkCount != null) this.watchedChunkCount = watchedChunkCount;
        if (lastPositionSec != null) this.lastPositionSec = lastPositionSec;

        this.lastAccessedAt = lastAccessedAt;
        if (completed != null) this.completed = completed;
        this.completedAt = completedAt;
        this.lastSeenSec = lastSeenSec;
        this.lastClientEpochMs = lastClientEpochMs;
    }
}
