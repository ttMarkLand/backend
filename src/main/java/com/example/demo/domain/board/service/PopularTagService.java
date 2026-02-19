package com.example.demo.domain.board.service;

import com.example.demo.domain.board.dto.BoardDtos.PopularTagItemRes;
import com.example.demo.domain.board.dto.BoardDtos.PopularTagsRes;
import com.example.demo.domain.board.repository.BoardTagStatsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.*;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PopularTagService {

    private static final ZoneId KST = ZoneId.of("Asia/Seoul");

    private final BoardResolverService boardResolverService;
    private final BoardTagStatsRepository boardTagStatsRepository;

    public PopularTagsRes getPopularTags(String boardCode) {
        Long boardId = boardResolverService.getBoardId(boardCode);
        LocalDate weekStart = LocalDate.now(KST).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        return getPopularTagsCached(boardCode, boardId, weekStart);
    }

    @Cacheable(cacheNames = "popularTags", key = "#boardId + ':' + #weekStart")
    public PopularTagsRes getPopularTagsCached(String boardCode, Long boardId, LocalDate weekStart) {
        LocalDate weekEnd = weekStart.plusDays(7);

        LocalDateTime from = weekStart.atStartOfDay();
        LocalDateTime to = weekEnd.atStartOfDay();

        List<PopularTagItemRes> tags = boardTagStatsRepository.findPopularTags(boardId, from, to, 10);

        return new PopularTagsRes(boardCode, weekStart, weekEnd, tags);
    }
}