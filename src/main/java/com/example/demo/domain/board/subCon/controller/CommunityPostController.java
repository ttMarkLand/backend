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
import com.example.demo.domain.board.subCon.service.SubPostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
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
    private final SubPostService subPostService;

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
                null,
                q,
                page,
                size
        ));
    }

    @GetMapping("/{postId}")
    public PostUseCase.PostDetail detail(
            @PathVariable String boardCode,
            @PathVariable Long postId,
            // ✅ incView 파라미터를 삭제하고, 인증된 유저 정보를 받습니다. (비회원이면 null)
            @AuthenticationPrincipal CustomUserDetails user,
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        // 1. 게시판 유효성 검사
        var board = boardLookupService.getActiveByCodeOrThrow(boardCode);

        // 2. 로그인한 유저의 ID 추출 (로그인 안 한 상태면 null)
        Long requesterId = (user != null && user.getId() != null) ? user.getId() : null;

        boolean shouldIncreaseView = true;
        String viewCookieName = "viewed_post_" + postId;
        Cookie[] cookies = request.getCookies();

        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookie.getName().equals(viewCookieName)) {
                    shouldIncreaseView = false; // 이미 본 글이면 조회수 증가 X
                    break;
                }
            }
        }
        if (shouldIncreaseView) {
            Cookie newCookie = new Cookie(viewCookieName, "true");
            newCookie.setMaxAge(60 * 60 * 24); // 24시간(초 단위)
            newCookie.setPath("/"); // 모든 경로에서 유효
            response.addCookie(newCookie);
        }
        // 3. ✅ 서비스 호출: 프론트엔드의 요청이 아닌, 백엔드가 직접 유저 ID를 기반으로
        // 조회수 증가 여부와 '내가 좋아요 눌렀는지' 여부를 판단합니다.
        var detail = postUseCase.get(postId, requesterId,shouldIncreaseView);

        // 4. 게시판 ID 매칭 검증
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

    @PatchMapping("/{postId}")
    public void update(
            @PathVariable String boardCode,
            @PathVariable Long postId,
            @AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody PostUpdateReq req
    ) {
        Long requesterId = requireUserId(user);

        var board = boardLookupService.getActiveByCodeOrThrow(boardCode);

        // ✅ 수정: false 대신 requesterId 전달
        var detail = postUseCase.get(postId, requesterId, false);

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

        // ✅ 수정: false 대신 requesterId 전달
        var detail = postUseCase.get(postId, requesterId, false);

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


    @PostMapping("/{postId}/like")
    public ResponseEntity<String> likePost(
            @PathVariable String boardCode,
            @PathVariable Long postId,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        Long requesterId = requireUserId(user);
        postUseCase.toggleLike(postId, requesterId);
        return ResponseEntity.ok("추천되었습니다.");
    }


    private Long requireUserId(CustomUserDetails user) {
        if (user == null || user.getId() == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        return user.getId();
    }
}
