package com.example.demo.domain.mentoring.controller;

import com.example.demo.base.enums.MentoringCommunityCategory;
import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.mentoring.dto.*;
import com.example.demo.domain.mentoring.service.MentoringCommunityService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({
        "/api/mentoring/community/posts",
        "/api/mentoring/posts"
})
public class MentoringCommunityController {

    private final MentoringCommunityService mentoringCommunityService;

    public MentoringCommunityController(MentoringCommunityService mentoringCommunityService) {
        this.mentoringCommunityService = mentoringCommunityService;
    }

    // =========================================================
    // Posts
    // =========================================================

    @GetMapping
    public ResponseEntity<Page<MentoringCommunityPostListItemRes>> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) MentoringCommunityCategory category,
            @RequestParam(required = false) Long mentoringPostId,
            @RequestParam(required = false, defaultValue = "latest") String sort,
            @RequestParam(required = false, defaultValue = "0") int pageNumber,
            @RequestParam(required = false, defaultValue = "20") int pageSize
    ) {
        MentoringCommunityPostSearchCond cond =
                new MentoringCommunityPostSearchCond(q, category, mentoringPostId, sort);

        return ResponseEntity.ok(mentoringCommunityService.listPosts(cond, pageNumber, pageSize));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MentoringCommunityPostDetailRes> detail(@PathVariable Long id) {
        return ResponseEntity.ok(mentoringCommunityService.getPost(id));
    }

    @PostMapping
    public ResponseEntity<IdRes> create(
            @AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody CreateMentoringCommunityPostReq req
    ) {
        requireAuth(user);
        return ResponseEntity.ok(mentoringCommunityService.createPost(user, req));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Void> update(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long id,
            @Valid @RequestBody UpdateMentoringCommunityPostReq req
    ) {
        requireAuth(user);
        mentoringCommunityService.updatePost(user, id, req);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long id
    ) {
        requireAuth(user);
        mentoringCommunityService.deletePost(user, id);
        return ResponseEntity.ok().build();
    }

    // =========================================================
    // Comments
    // =========================================================

    @GetMapping("/{postId}/comments")
    public ResponseEntity<List<MentoringCommunityCommentRes>> listComments(@PathVariable Long postId) {
        return ResponseEntity.ok(mentoringCommunityService.listComments(postId));
    }

    @PostMapping("/{postId}/comments")
    public ResponseEntity<IdRes> createComment(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long postId,
            @Valid @RequestBody CreateMentoringCommunityCommentReq req
    ) {
        requireAuth(user);
        return ResponseEntity.ok(mentoringCommunityService.createComment(user, postId, req));
    }

    @DeleteMapping("/{postId}/comments/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long postId,
            @PathVariable Long commentId
    ) {
        requireAuth(user);
        mentoringCommunityService.deleteComment(user, postId, commentId);
        return ResponseEntity.ok().build();
    }

    private void requireAuth(CustomUserDetails user) {
        if (user == null) throw new IllegalArgumentException("로그인이 필요합니다.");
    }
}
