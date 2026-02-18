package com.example.demo.domain.mentoring.entity;

import com.example.demo.base.entity.BasePostEntity;
import com.example.demo.base.enums.MentoringCommunityCategory;
import com.example.demo.domain.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@ToString(exclude = {"author", "mentoringPost"})
@Entity
@Table(name = "mentoring_community_posts")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MentoringCommunityPost extends BasePostEntity {

    // =========================
    // FK 컬럼(쓰기용)
    // =========================

    /**
     * 멘토링 상품(mentoring_posts)과 연결하고 싶을 때 사용.
     * 전체 커뮤니티 글로도 쓰기 위해 NULL 허용.
     */
    @Column(name = "mentoring_post_id")
    private Long mentoringPostId;

    /** 작성자(멘토/멘티 포함 모든 유저) */
    @Column(name = "author_id", nullable = false)
    private Long authorId;

    // =========================
    // 연관관계(읽기 전용)
    // =========================

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "mentoring_post_id",
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_mcp_mentoring_post")
    )
    private MentoringPost mentoringPost;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "author_id",
            nullable = false,
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_mcp_author")
    )
    private User author;

    // =========================
    // 도메인 필드
    // =========================

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 20)
    private MentoringCommunityCategory category;

    @Column(name = "is_pinned", nullable = false)
    private Boolean isPinned = false;

    @Column(name = "like_count", nullable = false)
    private Integer likeCount = 0;

    @Column(name = "comment_count", nullable = false)
    private Integer commentCount = 0;

    // =========================
    // 편의 메서드
    // =========================
    public void increaseCommentCount() {
        this.commentCount = (this.commentCount == null ? 0 : this.commentCount) + 1;
    }

    public void decreaseCommentCount() {
        int cur = (this.commentCount == null ? 0 : this.commentCount);
        this.commentCount = Math.max(0, cur - 1);
    }

    public void increaseLikeCount() {
        this.likeCount = (this.likeCount == null ? 0 : this.likeCount) + 1;
    }

    public void decreaseLikeCount() {
        int cur = (this.likeCount == null ? 0 : this.likeCount);
        this.likeCount = Math.max(0, cur - 1);
    }

    // =========================
    // 팩토리 (선택)
    // =========================
    public static MentoringCommunityPost create(
            Long mentoringPostId,
            Long authorId,
            MentoringCommunityCategory category,
            String title,
            String content,
            boolean pinned
    ) {
        MentoringCommunityPost p = new MentoringCommunityPost();
        p.setMentoringPostId(mentoringPostId);
        p.setAuthorId(authorId);
        p.setCategory(category);
        p.setTitle(title);
        p.setContent(content);
        p.setIsPinned(pinned);
        p.setLikeCount(0);
        p.setCommentCount(0);
        return p;
    }
}
