package com.example.demo.domain.board.subCon.controller;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.board.dto.PostCreateReq;
import com.example.demo.domain.board.dto.PostCreateRes;
import com.example.demo.domain.board.dto.PostUpdateReq;
import com.example.demo.domain.board.service.CommentService;
import com.example.demo.domain.board.subCon.dto.CommentCreateReq;
import com.example.demo.domain.board.subCon.dto.CommentRes;
import com.example.demo.domain.board.subCon.dto.PostUseCase;
import com.example.demo.domain.board.subCon.repository.BoardStatusJpaRepository;
import com.example.demo.domain.board.subCon.service.BoardLookupService;
import com.example.demo.domain.board.subCon.service.SubCommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/subcommunity/boards/{boardCode}/posts")
public class CommunityPostController {

    private final BoardLookupService boardLookupService;
    private final BoardStatusJpaRepository boardStatusJpaRepository;
    private final PostUseCase postUseCase;
    private final SubCommentService subCommentService;

    @GetMapping
    public Page<PostUseCase.PostSummary> list(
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

        if (!board.getId().equals(detail.boardId())) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND);
        }

        return detail;
    }

    // 기존 @PostMapping("/add") 에서 수정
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

    // 기존 @PutMapping("/up/{postId}") 에서 프론트 규격에 맞춰 PATCH 로 수정
    @PatchMapping("/{postId}")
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

    // 기존 @DeleteMapping("/del/{postId}") 에서 수정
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

    // 1. 댓글 목록 조회
    @GetMapping("/{postId}/comments")
    public ResponseEntity<List<CommentRes>> getComments(
            @PathVariable String boardCode,
            @PathVariable Long postId
    ) {
        List<CommentRes> comments = subCommentService.getComments(boardCode, postId);
        return ResponseEntity.ok(comments);
    }

    // 2. 댓글 작성
    @PostMapping("/{postId}/comments")
    public ResponseEntity<Map<String, Long>> createComment(
            @PathVariable String boardCode,
            @PathVariable Long postId,
            @AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody CommentCreateReq req
    ) {
        Long requesterId = requireUserId(user);

        Long commentId = subCommentService.createComment(boardCode, postId, requesterId, req);

        return ResponseEntity.ok(Map.of("commentId", commentId));
    }

    // 3. 댓글 삭제
    @DeleteMapping("/{postId}/comments/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable String boardCode,
            @PathVariable Long postId,
            @PathVariable Long commentId,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        Long requesterId = requireUserId(user);

        subCommentService.deleteComment(boardCode, postId, commentId, requesterId);

        return ResponseEntity.ok().build();
    }


    @PostMapping("/{postId}/likes")
    public ResponseEntity<String> likePost(
            @PathVariable String boardCode,
            @PathVariable Long postId,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        Long requesterId = requireUserId(user);
        // TODO: 중복 추천 방지를 위해 PostLike 테이블에서 이력 조회 로직 필요
        // postUseCase.like(postId, requesterId);
        return ResponseEntity.ok("추천되었습니다.");
    }


    private Long requireUserId(CustomUserDetails user) {
        if (user == null || user.getId() == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        return user.getId();
    }
}
