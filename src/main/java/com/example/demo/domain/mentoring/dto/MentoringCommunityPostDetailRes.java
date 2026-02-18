package com.example.demo.domain.mentoring.dto;

import com.example.demo.base.enums.MentoringCommunityCategory;

import java.time.LocalDateTime;
import java.util.List;

public record MentoringCommunityPostDetailRes(
        Long id,
        MentoringCommunityCategory category,
        String title,
        String content,
        boolean isPinned,
        int likeCount,
        int commentCount,

        Long mentoringPostId,
        Long authorId,
        String authorName,

        List<String> tags,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
