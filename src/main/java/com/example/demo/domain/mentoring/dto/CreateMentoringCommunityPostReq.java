package com.example.demo.domain.mentoring.dto;

import com.example.demo.base.enums.MentoringCommunityCategory;

import java.util.List;

public record CreateMentoringCommunityPostReq(
        Long mentoringPostId,                 // null 허용(전체 커뮤니티 글)
        MentoringCommunityCategory category,  // NOTICE/QNA/FREE/REVIEW
        String title,
        String content,
        Boolean isPinned,                     // null이면 false로 처리 권장
        List<String> tags                     // 우선 미사용 가능
) {}
