package com.example.demo.domain.board.subCon.controller;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.board.dto.PostCreateReq;
import com.example.demo.domain.board.dto.PostCreateRes;
import com.example.demo.domain.board.dto.PostUpdateReq;
import com.example.demo.domain.board.subCon.PostUseCase;
import com.example.demo.domain.board.subCon.repository.BoardStatusJpaRepository;
import com.example.demo.domain.board.subCon.service.BoardLookupService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/subcommunity/boards/{boardCode}/posts")
public class CommunityPostController {

    private final BoardLookupService boardLookupService;
    private final BoardStatusJpaRepository boardStatusJpaRepository;
    private final PostUseCase postUseCase;

    @GetMapping
    public PostUseCase.PostPageResult list(
            @PathVariable String boardCode,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String q
    ) {
        var board = boardLookupService.getActiveByCodeOrThrow(boardCode);

        return postUseCase.search(new PostUseCase.PostSearchQuery(
                board.getId(),
                q,
                page,
                size
        ));
    }

    @GetMapping("/{postId}")
    public PostUseCase.PostDetail detail(
            @PathVariable String boardCode,
            @PathVariable Long postId,
            @RequestParam(name = "incView", defaultValue = "false") boolean incView
    ) {
        var board = boardLookupService.getActiveByCodeOrThrow(boardCode);

        var detail = postUseCase.get(postId, incView);

        // URL의 boardCode와 post의 boardId가 일치하지 않으면 404 처리
        if (!board.getId().equals(detail.boardId())) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND);
        }

        return detail;
    }

    @PostMapping
    public PostCreateRes create(
            @PathVariable String boardCode,
            @AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody PostCreateReq req
    ) {
        Long requesterId = requireUserId(user);

        var board = boardLookupService.getActiveByCodeOrThrow(boardCode);

        String defaultStatus = boardStatusJpaRepository.findDefaultStatusCode(board.getId())
                .orElseThrow(() -> new BusinessException(ErrorCode.BAD_REQUEST));

        Long postId = postUseCase.create(new PostUseCase.PostCreateCommand(
                board.getId(),
                req.title(),
                req.content(),
                requesterId,
                defaultStatus
        ));

        return new PostCreateRes(postId);
    }

    @PutMapping("/{postId}")
    public void update(
            @PathVariable String boardCode,
            @PathVariable Long postId,
            @AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody PostUpdateReq req
    ) {
        Long requesterId = requireUserId(user);

        var board = boardLookupService.getActiveByCodeOrThrow(boardCode);

        var detail = postUseCase.get(postId, false);
        if (!board.getId().equals(detail.boardId())) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND);
        }

        postUseCase.update(postId, requesterId, new PostUseCase.PostUpdateCommand(req.title(), req.content()));
    }

    @DeleteMapping("/{postId}")
    public void delete(
            @PathVariable String boardCode,
            @PathVariable Long postId,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        Long requesterId = requireUserId(user);

        var board = boardLookupService.getActiveByCodeOrThrow(boardCode);

        var detail = postUseCase.get(postId, false);
        if (!board.getId().equals(detail.boardId())) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND);
        }

        postUseCase.delete(postId, requesterId);
    }

    private Long requireUserId(CustomUserDetails user) {
        if (user == null || user.getId() == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        return user.getId();
    }
}
