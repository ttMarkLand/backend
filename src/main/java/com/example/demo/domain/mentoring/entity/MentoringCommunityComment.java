package com.example.demo.domain.mentoring.entity;

import com.example.demo.base.entity.BaseTimeEntity;
import com.example.demo.domain.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@ToString(exclude = {"post", "author", "parent"})
@Entity
@Table(name = "mentoring_community_comments")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MentoringCommunityComment extends BaseTimeEntity {

    // =========================
    // FK 컬럼(쓰기용)
    // =========================

    @Column(name = "community_post_id", nullable = false)
    private Long communityPostId;

    @Column(name = "author_id", nullable = false)
    private Long authorId;

    @Column(name = "parent_comment_id")
    private Long parentCommentId;

    // =========================
    // 연관관계(읽기 전용)
    // =========================

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "community_post_id",
            nullable = false,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_mcc_post")
    )
    private MentoringCommunityPost post;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "author_id",
            nullable = false,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_mcc_author")
    )
    private User author;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "parent_comment_id",
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_mcc_parent")
    )
    private MentoringCommunityComment parent;

    // =========================
    // 내용
    // =========================

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    // =========================
    // 팩토리 (선택)
    // =========================
    public static MentoringCommunityComment create(
            Long communityPostId,
            Long authorId,
            Long parentCommentId,
            String content
    ) {
        MentoringCommunityComment c = new MentoringCommunityComment();
        c.setCommunityPostId(communityPostId);
        c.setAuthorId(authorId);
        c.setParentCommentId(parentCommentId);
        c.setContent(content);
        return c;
    }
}
