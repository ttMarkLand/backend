package com.example.demo.domain.board.cotroller;

import com.example.demo.domain.board.dto.BoardDtos.BoardStatusesRes;
import com.example.demo.domain.board.dto.BoardDtos.PopularTagsRes;
import com.example.demo.domain.board.service.BoardStatusService;
import com.example.demo.domain.board.service.PopularTagService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/boards")
public class BoardMetaController {

    private final BoardStatusService boardStatusService;
    private final PopularTagService popularTagService;

    @GetMapping("/{boardCode}/statuses")
    public BoardStatusesRes statuses(@PathVariable String boardCode) {
        return boardStatusService.getStatuses(boardCode);
    }

    @GetMapping("/{boardCode}/popular-tags")
    public PopularTagsRes popularTags(@PathVariable String boardCode) {
        return popularTagService.getPopularTags(boardCode);
    }
}