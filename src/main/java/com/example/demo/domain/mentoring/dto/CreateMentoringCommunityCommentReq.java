package com.example.demo.domain.mentoring.dto;

public record CreateMentoringCommunityCommentReq(
        Long parentCommentId,   // 대댓글이면 부모댓글 id, 아니면 null
        String content
) {}
