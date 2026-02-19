package com.example.demo.domain.board.cotroller;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.board.dto.BoardDtos.*;
import com.example.demo.domain.board.service.BoardPostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/boards/{boardCode}/posts")
public class BoardPostController {

    private final BoardPostService boardPostService;

    @GetMapping
    public Page<PostListItemRes> list(
            @PathVariable String boardCode,
            @RequestParam(required = false) String statusCode,
            @RequestParam(required = false) String tagKey,
            @RequestParam(required = false) String q,
            Pageable pageable
    ) {
        // pageable 기본값이 필요하면 여기서 PageRequest로 강제해도 됨
        return boardPostService.search(boardCode, statusCode, tagKey, q, pageable);
    }

    @GetMapping("/{postId}")
    public PostDetailRes detail(
            @PathVariable String boardCode,
            @PathVariable Long postId
    ) {
        return boardPostService.getDetail(boardCode, postId);
    }

    @PostMapping
    public Long create(
            @PathVariable String boardCode,
            @RequestBody @Valid PostCreateReq req,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        if (user == null) throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        return boardPostService.create(boardCode, req, user.getId());
    }

    @PatchMapping("/{postId}")
    public void update(
            @PathVariable String boardCode,
            @PathVariable Long postId,
            @RequestBody @Valid PostUpdateReq req,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        if (user == null) throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        boardPostService.update(boardCode, postId, req, user.getId());
    }

    @DeleteMapping("/{postId}")
    public void delete(
            @PathVariable String boardCode,
            @PathVariable Long postId,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        if (user == null) throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        boardPostService.softDelete(boardCode, postId, user.getId());
    }

    @PatchMapping("/{postId}/status")
    public void updateStatus(
            @PathVariable String boardCode,
            @PathVariable Long postId,
            @RequestBody @Valid PostStatusUpdateReq req,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        if (user == null) throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        boardPostService.updateStatus(boardCode, postId, req.statusCode(), user.getId());
    }
}