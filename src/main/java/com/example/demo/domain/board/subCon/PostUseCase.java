package com.example.demo.domain.board.subCon;

import java.time.LocalDateTime;
import java.util.List;

public interface PostUseCase {

    Long create(PostCreateCommand command);

    PostDetail get(Long postId, boolean increaseView);

    PostPageResult search(PostSearchQuery query);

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
            String authorDisplayName,
            String title,
            String content,
            int viewCount,
            int likeCount,
            int commentCount,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
    }

    record PostSummary(
            Long postId,
            Long boardId,
            String title,
            String authorDisplayName,
            int viewCount,
            int commentCount,
            LocalDateTime createdAt
    ) {
    }

    record PostPageResult(
            List<PostSummary> items,
            int page,
            int size,
            long totalElements
    ) {
    }
}
