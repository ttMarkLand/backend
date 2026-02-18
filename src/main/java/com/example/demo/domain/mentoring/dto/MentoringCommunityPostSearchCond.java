package com.example.demo.domain.mentoring.dto;

import com.example.demo.base.enums.MentoringCommunityCategory;

public record MentoringCommunityPostSearchCond(
        String q,                              // 검색어(제목/내용)
        MentoringCommunityCategory category,   // null이면 전체
        Long mentoringPostId,                  // null이면 전체 커뮤니티
        String sort                            // "latest" | "popular" (null이면 latest)
) {}
