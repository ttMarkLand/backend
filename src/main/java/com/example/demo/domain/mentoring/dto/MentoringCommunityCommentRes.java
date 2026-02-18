package com.example.demo.domain.mentoring.dto;

import java.time.LocalDateTime;

public record MentoringCommunityCommentRes(
        Long id,
        Long postId,
        Long authorId,
        String authorName,
        Long parentCommentId,
        String content,
        LocalDateTime createdAt
) {}
