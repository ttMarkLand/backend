package com.example.demo.domain.board.subCon.service;

import com.example.demo.domain.board.entity.Post;
import com.example.demo.domain.board.subCon.dto.SubCommunityDashboardRes;
import com.example.demo.domain.board.subCon.repository.PostJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SubCommunityDashboardService {

    private static final int HOT_POST_COUNT = 5;

    private final PostJpaRepository postJpaRepository;

    public SubCommunityDashboardRes getDashboard() {
        // 1. 게시판별 통계 조회
        List<Object[]> rawStats = postJpaRepository.findBoardStats();
        List<SubCommunityDashboardRes.BoardStat> boardStats = rawStats.stream()
                .map(row -> new SubCommunityDashboardRes.BoardStat(
                        ((Number) row[0]).longValue(), // boardId
                        (String) row[1], // boardCode
                        (String) row[2], // boardName
                        ((Number) row[3]).longValue(), // postCount
                        ((Number) row[4]).longValue(), // totalViewCount
                        ((Number) row[5]).longValue() // totalLikeCount
                ))
                .toList();

        // 2. 전체 게시글 수 집계
        long totalPosts = boardStats.stream()
                .mapToLong(SubCommunityDashboardRes.BoardStat::postCount)
                .sum();

        // 3. 인기글 TOP 5 조회 (author join fetch)
        List<Post> hotRaw = postJpaRepository.findHotPosts(
                PageRequest.of(0, HOT_POST_COUNT));
        List<SubCommunityDashboardRes.HotPost> hotPosts = hotRaw.stream()
                .map(p -> new SubCommunityDashboardRes.HotPost(
                        p.getId(),
                        p.getBoard() != null ? p.getBoard().getBoardCode() : "",
                        p.getTitle(),
                        p.getAuthor() != null ? p.getAuthor().getNickname() : "알 수 없음",
                        p.getLikeCount(),
                        p.getViewCount(),
                        p.getCommentCount(),
                        p.getCreatedAt()))
                .toList();

        return new SubCommunityDashboardRes(totalPosts, boardStats, hotPosts);
    }
}
