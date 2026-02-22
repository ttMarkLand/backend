package com.example.demo.domain.board.subCon.controller;

import com.example.demo.domain.board.subCon.dto.SubCommunityDashboardRes;
import com.example.demo.domain.board.subCon.service.SubCommunityDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/subcommunity/dashboard")
public class SubCommunityDashboardController {

    private final SubCommunityDashboardService dashboardService;

    /**
     * 서브커뮤니티 홈 대시보드 통계 조회 (공개 API — 인증 불필요)
     * - 전체 게시글 수
     * - 게시판별 글 수 / 조회수 / 좋아요 수
     * - 인기글 TOP 5 (좋아요 순)
     */
    @GetMapping
    public SubCommunityDashboardRes getDashboard() {
        return dashboardService.getDashboard();
    }
}
