package com.example.demo.domain.board.subCon.controller;


import com.example.demo.domain.board.subCon.dto.PostUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/subcommunity/posts")
public class CommunityAllPostController {
    private final PostUseCase postUseCase;

    // 전체 게시판의 최신 글 목록 조회
    @GetMapping
    public Page<PostUseCase.PostSummary> listAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String q
    ) {
        // boardId에 null을 전달하여 특정 게시판 필터링 없이 전체를 조회합니다.
        // (단, PostRepositoryImpl의 Querydsl 조건문에서 boardId가 null일 때 조건을 무시하도록 구현되어 있어야 합니다.)
        return postUseCase.search(new PostUseCase.PostSearchQuery(
                null, // boardId = null
                "SUBCOMMUNITY",
                q,
                page,
                size
        ));
    }

}
