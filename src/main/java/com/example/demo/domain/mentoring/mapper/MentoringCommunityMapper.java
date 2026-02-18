package com.example.demo.domain.mentoring.mapper;

import com.example.demo.domain.mentoring.dto.*;
import com.example.demo.domain.mentoring.entity.MentoringCommunityComment;
import com.example.demo.domain.mentoring.entity.MentoringCommunityPost;
import com.example.demo.domain.user.entity.User;

import java.util.List;

public final class MentoringCommunityMapper {

    private MentoringCommunityMapper() {}

    // =========================
    // Post -> DTO
    // =========================

    public static MentoringCommunityPostListItemRes toListItemRes(
            MentoringCommunityPost e,
            String excerpt,
            List<String> tags
    ) {
        if (e == null) return null;

        return new MentoringCommunityPostListItemRes(
                e.getId(),
                e.getCategory(),
                e.getTitle(),
                excerpt,
                Boolean.TRUE.equals(e.getIsPinned()),
                nvl(e.getLikeCount()),
                nvl(e.getCommentCount()),
                e.getMentoringPostId(),
                e.getAuthorId(),
                resolveAuthorName(e.getAuthor()),
                tags,
                e.getCreatedAt()
        );
    }

    public static MentoringCommunityPostDetailRes toDetailRes(
            MentoringCommunityPost e,
            List<String> tags
    ) {
        if (e == null) return null;

        return new MentoringCommunityPostDetailRes(
                e.getId(),
                e.getCategory(),
                e.getTitle(),
                e.getContent(),
                Boolean.TRUE.equals(e.getIsPinned()),
                nvl(e.getLikeCount()),
                nvl(e.getCommentCount()),
                e.getMentoringPostId(),
                e.getAuthorId(),
                resolveAuthorName(e.getAuthor()),
                tags,
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }

    // =========================
    // Req -> Entity (create/update)
    // =========================

    /**
     * ✅ protected 생성자 문제 방지:
     * 엔티티의 static factory(create)를 사용
     */
    public static MentoringCommunityPost toNewEntity(
            Long authorId,
            CreateMentoringCommunityPostReq req
    ) {
        boolean pinned = Boolean.TRUE.equals(req.isPinned());
        return MentoringCommunityPost.create(
                req.mentoringPostId(),
                authorId,
                req.category(),
                req.title(),
                req.content(),
                pinned
        );
    }

    /**
     * 부분 업데이트: null 필드는 유지
     */
    public static void applyUpdate(
            MentoringCommunityPost target,
            UpdateMentoringCommunityPostReq req
    ) {
        if (target == null || req == null) return;

        if (req.category() != null) target.setCategory(req.category());
        if (req.title() != null) target.setTitle(req.title());
        if (req.content() != null) target.setContent(req.content());
        if (req.isPinned() != null) target.setIsPinned(req.isPinned());
        // tags는 테이블/엔티티가 아직 없으니 서비스에서 별도로 처리(현재는 ignore)
    }

    // =========================
    // Comment -> DTO
    // =========================

    public static MentoringCommunityCommentRes toCommentRes(MentoringCommunityComment e) {
        if (e == null) return null;

        return new MentoringCommunityCommentRes(
                e.getId(),
                e.getCommunityPostId(),
                e.getAuthorId(),
                resolveAuthorName(e.getAuthor()),
                e.getParentCommentId(),
                e.getContent(),
                e.getCreatedAt()
        );
    }

    // =========================
    // Req -> Entity (comment create)
    // =========================

    /**
     * ✅ protected 생성자 문제 방지:
     * 엔티티의 static factory(create)를 사용
     */
    public static MentoringCommunityComment toNewCommentEntity(
            Long postId,
            Long authorId,
            CreateMentoringCommunityCommentReq req
    ) {
        return MentoringCommunityComment.create(
                postId,
                authorId,
                req.parentCommentId(),
                req.content()
        );
    }

    // =========================
    // Helpers
    // =========================

    private static int nvl(Integer v) {
        return v == null ? 0 : v;
    }

    private static String resolveAuthorName(User u) {
        if (u == null) return null;

        // ✅ 실서비스에서는 너희 User 필드에 맞게 하나만 남기는 걸 추천
        try {
            var m = u.getClass().getMethod("getNickname");
            Object v = m.invoke(u);
            if (v instanceof String s && !s.isBlank()) return s;
        } catch (Exception ignored) {}

        try {
            var m = u.getClass().getMethod("getName");
            Object v = m.invoke(u);
            if (v instanceof String s && !s.isBlank()) return s;
        } catch (Exception ignored) {}

        try {
            var m = u.getClass().getMethod("getUsername");
            Object v = m.invoke(u);
            if (v instanceof String s && !s.isBlank()) return s;
        } catch (Exception ignored) {}

        try {
            var m = u.getClass().getMethod("getEmail");
            Object v = m.invoke(u);
            if (v instanceof String s && !s.isBlank()) return s;
        } catch (Exception ignored) {}

        return null;
    }
}
