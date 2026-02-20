package com.example.demo.domain.board.subCon.dto;

import java.time.LocalDateTime;

public record MyActivityRes(
        String id,          // 식별자 (ex: "post_1", "comment_5")
        String type,        // "게시글", "댓글"
        String title,       // 제목 또는 댓글 내용
        String where,       // 작성 위치 (게시판 이름 등)
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        String status,      // "게시", "임시저장" 등
        Stats stats
) {
    public record Stats(
            Integer views,
            Integer likes,
            Integer comments
    ) {
    }
}
