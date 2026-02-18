package com.example.demo.domain.mentoring.service;

import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.mentoring.dto.*;
import com.example.demo.domain.mentoring.entity.MentoringCommunityComment;
import com.example.demo.domain.mentoring.entity.MentoringCommunityPost;
import com.example.demo.domain.mentoring.mapper.MentoringCommunityMapper;
import com.example.demo.domain.mentoring.repository.MentoringCommunityCommentRepository;
import com.example.demo.domain.mentoring.repository.MentoringCommunityPostRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class MentoringCommunityService {

    private final MentoringCommunityPostRepository postRepository;
    private final MentoringCommunityCommentRepository commentRepository;

    public MentoringCommunityService(
            MentoringCommunityPostRepository postRepository,
            MentoringCommunityCommentRepository commentRepository
    ) {
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
    }

    // =========================================================
    // Posts
    // =========================================================

    public Page<MentoringCommunityPostListItemRes> listPosts(
            MentoringCommunityPostSearchCond cond,
            int pageNumber,
            int pageSize
    ) {
        Pageable pageable = PageRequest.of(
                Math.max(0, pageNumber),
                clampPageSize(pageSize),
                buildSort(cond == null ? null : cond.sort())
        );

        Page<MentoringCommunityPost> page = postRepository.search(
                cond == null ? null : cond.mentoringPostId(),
                cond == null ? null : cond.category(),
                normalize(cond == null ? null : cond.q()),
                pageable
        );

        return page.map(e -> MentoringCommunityMapper.toListItemRes(
                e,
                makeExcerpt(e.getContent(), 90),
                List.of()
        ));
    }

    public MentoringCommunityPostDetailRes getPost(Long id) {
        MentoringCommunityPost post = getPostEntityOrThrow(id);
        return MentoringCommunityMapper.toDetailRes(post, List.of());
    }

    public IdRes createPost(CustomUserDetails user, CreateMentoringCommunityPostReq req) {
        long userId = requireUserId(user);
        validateCreateReq(req);

        MentoringCommunityPost entity = MentoringCommunityMapper.toNewEntity(userId, req);
        MentoringCommunityPost saved = postRepository.save(entity);
        return new IdRes(saved.getId());
    }

    public void updatePost(CustomUserDetails user, Long id, UpdateMentoringCommunityPostReq req) {
        long userId = requireUserId(user);

        MentoringCommunityPost post = getPostEntityOrThrow(id);
        ensureOwner(userId, post.getAuthorId());

        MentoringCommunityMapper.applyUpdate(post, req);
    }

    public void deletePost(CustomUserDetails user, Long id) {
        long userId = requireUserId(user);

        MentoringCommunityPost post = getPostEntityOrThrow(id);
        ensureOwner(userId, post.getAuthorId());

        postRepository.delete(post);
    }

    // =========================================================
    // Comments
    // =========================================================

    public List<MentoringCommunityCommentRes> listComments(Long postId) {
        getPostEntityOrThrow(postId);

        return commentRepository.findByCommunityPostIdOrderByCreatedAtAsc(postId)
                .stream()
                .map(MentoringCommunityMapper::toCommentRes)
                .toList();
    }

    public IdRes createComment(CustomUserDetails user, Long postId, CreateMentoringCommunityCommentReq req) {
        long userId = requireUserId(user);
        validateCommentReq(req);

        MentoringCommunityPost post = getPostEntityOrThrow(postId);

        if (req.parentCommentId() != null) {
            MentoringCommunityComment parent = commentRepository.findById(req.parentCommentId())
                    .orElseThrow(() -> new IllegalArgumentException("부모 댓글을 찾을 수 없습니다."));
            if (!postId.equals(parent.getCommunityPostId())) {
                throw new IllegalArgumentException("부모 댓글이 다른 게시글에 속해 있습니다.");
            }
        }

        MentoringCommunityComment entity = MentoringCommunityMapper.toNewCommentEntity(postId, userId, req);
        MentoringCommunityComment saved = commentRepository.save(entity);

        post.increaseCommentCount();

        return new IdRes(saved.getId());
    }

    public void deleteComment(CustomUserDetails user, Long postId, Long commentId) {
        long userId = requireUserId(user);

        MentoringCommunityPost post = getPostEntityOrThrow(postId);

        MentoringCommunityComment c = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("댓글을 찾을 수 없습니다."));

        if (!postId.equals(c.getCommunityPostId())) {
            throw new IllegalArgumentException("해당 게시글의 댓글이 아닙니다.");
        }

        ensureOwner(userId, c.getAuthorId());

        commentRepository.delete(c);
        post.decreaseCommentCount();
    }

    // =========================================================
    // Internals
    // =========================================================

    private MentoringCommunityPost getPostEntityOrThrow(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("게시글을 찾을 수 없습니다."));
    }

    /**
     * ✅ 너희 CustomUserDetails에 맞춘 최종 버전
     */
    private long requireUserId(CustomUserDetails user) {
        if (user == null) throw new IllegalArgumentException("로그인이 필요합니다.");
        Long id = user.getId();
        if (id == null) throw new IllegalArgumentException("로그인 정보(userId)를 확인할 수 없습니다.");
        return id;
    }

    private void ensureOwner(long me, Long ownerId) {
        if (ownerId == null || ownerId != me) {
            throw new IllegalArgumentException("권한이 없습니다.");
        }
    }

    private void validateCreateReq(CreateMentoringCommunityPostReq req) {
        if (req == null) throw new IllegalArgumentException("요청이 비어있습니다.");
        if (req.category() == null) throw new IllegalArgumentException("category는 필수입니다.");
        if (isBlank(req.title())) throw new IllegalArgumentException("title은 필수입니다.");
        if (isBlank(req.content())) throw new IllegalArgumentException("content는 필수입니다.");
    }

    private void validateCommentReq(CreateMentoringCommunityCommentReq req) {
        if (req == null) throw new IllegalArgumentException("요청이 비어있습니다.");
        if (isBlank(req.content())) throw new IllegalArgumentException("content는 필수입니다.");
    }

    private String normalize(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? "" : t;
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private int clampPageSize(int size) {
        if (size <= 0) return 20;
        return Math.min(size, 50);
    }

    private Sort buildSort(String sort) {
        String s = (sort == null ? "" : sort.trim().toLowerCase());
        if ("popular".equals(s)) {
            return Sort.by(Sort.Order.desc("likeCount"))
                    .and(Sort.by(Sort.Order.desc("commentCount")))
                    .and(Sort.by(Sort.Order.desc("createdAt")));
        }
        return Sort.by(Sort.Order.desc("createdAt"));
    }

    private String makeExcerpt(String content, int maxLen) {
        if (content == null) return "";
        String t = content.trim().replace("\n", " ").replace("\r", " ");
        if (t.length() <= maxLen) return t;
        return t.substring(0, Math.max(0, maxLen - 1)) + "…";
    }
}
