package com.example.demo.domain.board.subCon.dto;

import java.time.LocalDateTime;
import java.util.List;

public record SubCommunityDashboardRes(
        long totalPosts,
        List<BoardStat> boardStats,
        List<HotPost> hotPosts) {

    /** 게시판별 통계 */
    public record BoardStat(
            Long boardId,
            String boardCode,
            String boardName,
            long postCount,
            long totalViewCount,
            long totalLikeCount) {
    }

    /** 인기글 TOP N */
    public record HotPost(
            Long postId,
            String boardCode,
            String title,
            String authorNickname,
            int likeCount,
            int viewCount,
            int commentCount,
            LocalDateTime createdAt) {
    }
}
