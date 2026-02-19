package com.example.demo.domain.board.subCon.dto;

import java.time.LocalDateTime;

public record CommentRes(
        Long commentId,
        Long postId,
        Long authorId,
        Long parentCommentId, // 대댓글 계층 구조 렌더링을 위한 부모 ID (없으면 null)
        String content,
        boolean isAnswer,     // 질문글(QNA)의 답변 채택 여부
        LocalDateTime createdAt,
        LocalDateTime deletedAt,
        AuthorInfo author     // 프론트엔드의 author.nickname, author.avatarUrl 매핑용
) {
    // 프론트엔드 `author` 객체 스펙에 맞춘 내부 레코드
    public record AuthorInfo(
            Long userId,
            String nickname,
            String avatarUrl
    ) {
    }
}