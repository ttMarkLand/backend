package com.example.demo.domain.board.cotroller;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.board.dto.BoardDtos;
import com.example.demo.domain.board.dto.BoardDtos.CommentCreateReq;
import com.example.demo.domain.board.dto.BoardDtos.CommentItemRes;
import com.example.demo.domain.board.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/boards/{boardCode}/posts/{postId}/comments")
public class BoardCommentController {

    private final CommentService commentService;

    @GetMapping
    public List<CommentItemRes> list(
            @PathVariable String boardCode,
            @PathVariable Long postId
    ) {
        return commentService.list(boardCode, postId);
    }

    @PostMapping
    public Long create(
            @PathVariable String boardCode,
            @PathVariable Long postId,
            @RequestBody @Valid CommentCreateReq req,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        if (user == null) throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        return commentService.create(boardCode, postId, req, user.getId());
    }

    @DeleteMapping("/{commentId}")
    public void delete(
            @PathVariable String boardCode,
            @PathVariable Long postId,
            @PathVariable Long commentId,
            @RequestBody @Valid BoardDtos.CommentUpdateReq req,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        if (user == null) throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        commentService.update(boardCode, postId, commentId, req, user.getId());
    }
}