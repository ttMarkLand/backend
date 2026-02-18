package com.example.demo.domain.mentoring.dto;

import com.example.demo.base.enums.MentoringCommunityCategory;

import java.util.List;

public record UpdateMentoringCommunityPostReq(
        MentoringCommunityCategory category,  // null이면 유지
        String title,                         // null이면 유지
        String content,                       // null이면 유지
        Boolean isPinned,                     // null이면 유지
        List<String> tags                     // null이면 유지
) {}
