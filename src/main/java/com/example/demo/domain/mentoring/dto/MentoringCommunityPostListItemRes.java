package com.example.demo.domain.mentoring.dto;

import com.example.demo.base.enums.MentoringCommunityCategory;

import java.time.LocalDateTime;
import java.util.List;

public record MentoringCommunityPostListItemRes(
        Long id,
        MentoringCommunityCategory category,
        String title,
        String excerpt,              // 목록용 요약(서버에서 잘라서 내려주기)
        boolean isPinned,
        int likeCount,
        int commentCount,

        Long mentoringPostId,        // null 가능(전체 커뮤니티 글)
        Long authorId,
        String authorName,           // 닉네임/이름(없으면 null 가능)

        List<String> tags,           // 지금 당장은 null/빈 배열로 내려도 됨(추후 확장)
        LocalDateTime createdAt
) {}
