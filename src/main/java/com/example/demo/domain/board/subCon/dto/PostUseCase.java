package com.example.demo.domain.board.subCon.dto;

import org.springframework.data.domain.Page;

import java.time.LocalDateTime;

public interface PostUseCase {

    Long create(PostCreateCommand command);

    PostDetail get(Long postId, Long requesterUserId, boolean shouldIncreaseView);

    // 반환 타입을 스프링의 Page로 변경
    Page<PostSummary> search(PostSearchQuery query);

    void update(Long postId, Long requesterUserId, PostUpdateCommand command);

    void delete(Long postId, Long requesterUserId);


    record PostCreateCommand(
            Long boardId,
            String title,
            String content,
            Long authorId,
            String statusCode
    ) {
    }

    record PostUpdateCommand(
            String title,
            String content
    ) {
    }

    record PostSearchQuery(
            Long boardId,
            String moduleCode,
            String q,
            int page,
            int size
    ) {
    }

    record PostDetail(
            Long postId,
            Long boardId,
            String statusCode,
            Long authorId,
            String authorNickname,
            String title,
            String content,
            int viewCount,
            int likeCount,
            int commentCount,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            boolean isLikedByMe
    ) {
    }

    // 프론트엔드에서 필요로 하는 필드들 추가 (statusCode, authorId, likeCount 등)
    record PostSummary(
            Long postId,
            Long boardId,
            String statusCode,
            String title,
            Long authorId,
            String authorNickname,
            int viewCount,
            int likeCount,
            int commentCount,
            LocalDateTime createdAt
    ) {
    }

    void toggleLike(Long postId, Long userId);
}