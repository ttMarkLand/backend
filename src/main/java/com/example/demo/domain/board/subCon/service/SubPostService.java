package com.example.demo.domain.board.subCon.service;

import com.example.demo.domain.board.entity.Post;
import com.example.demo.domain.board.subCon.AuthorLookupPort;
import com.example.demo.domain.board.subCon.dto.PostUseCase;
import com.example.demo.domain.board.subCon.repository.PostRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SubPostService implements PostUseCase {

    private final PostRepositoryPort postRepo;
    private final AuthorLookupPort authorLookup;

    @Override
    public Long create(PostCreateCommand cmd) {
        Post post = Post.builder()
                .boardId(cmd.boardId())
                .statusCode(cmd.statusCode())
                .authorId(cmd.authorId())
                .title(cmd.title())
                .content(cmd.content())
                .build();
        return postRepo.save(post).getId();
    }

    @Override
    @Transactional(readOnly = true)
    public PostDetail get(Long postId, Long requesterUserId) {
        Post post = postRepo.findActiveById(postId)
                .orElseThrow(() -> new IllegalArgumentException("POST_NOT_FOUND"));
        boolean isAuthor = requesterUserId != null && post.getAuthorId().equals(requesterUserId);
        int currentViewCount = post.getViewCount();

        boolean isLikedByMe = false;
        if (requesterUserId != null) {
            isLikedByMe = postRepo.hasLiked(postId, requesterUserId);
        }
        String authorName = authorLookup.findDisplayNameById(post.getAuthorId())
                .orElse("알 수 없음");

        return new PostDetail(
                post.getId(),
                post.getBoardId(),
                post.getStatusCode(),
                post.getAuthorId(),
                authorName,
                post.getTitle(),
                post.getContent(),
                post.getViewCount(),
                post.getLikeCount(),
                post.getCommentCount(),
                post.getCreatedAt(),
                post.getUpdatedAt(),
                isLikedByMe
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PostSummary> search(PostSearchQuery query) {
        int size = Math.max(1, query.size());
        int page = Math.max(0, query.page());

        var result = postRepo.searchActive(query.boardId(), query.q(), page, size);

        List<PostSummary> items = result.items().stream().map(p -> {
            String authorName = authorLookup.findDisplayNameById(p.getAuthorId()).orElse("알 수 없음");
            return new PostSummary(
                    p.getId(),
                    p.getBoardId(),
                    p.getStatusCode(),
                    p.getTitle(),
                    p.getAuthorId(),
                    authorName,
                    p.getViewCount(),
                    p.getLikeCount(),
                    p.getCommentCount(),
                    p.getCreatedAt()
            );
        }).toList();

        // 스프링의 PageImpl을 사용하여 페이징 규격 통일
        return new PageImpl<>(items, PageRequest.of(page, size), result.totalElements());
    }

    @Override
    public void update(Long postId, Long requesterUserId, PostUpdateCommand cmd) {
        Post post = postRepo.findActiveById(postId)
                .orElseThrow(() -> new IllegalArgumentException("POST_NOT_FOUND"));

        if (!post.getAuthorId().equals(requesterUserId)) {
            throw new IllegalArgumentException("FORBIDDEN");
        }

        if (cmd.title() != null) post.setTitle(cmd.title());
        if (cmd.content() != null) post.setContent(cmd.content());
        postRepo.save(post);
    }

    @Override
    public void delete(Long postId, Long requesterUserId) {
        Post post = postRepo.findActiveById(postId)
                .orElseThrow(() -> new IllegalArgumentException("POST_NOT_FOUND"));

        if (!post.getAuthorId().equals(requesterUserId)) {
            throw new IllegalArgumentException("FORBIDDEN");
        }

        postRepo.softDelete(postId);
    }

    // domain/board/subCon/service/SubPostService.java
    @Override
    @Transactional
    public void toggleLike(Long postId, Long userId) {
        // 1. 이미 좋아요를 눌렀는지 확인 (postLikeRepo 등이 필요함)
        boolean alreadyLiked = postRepo.hasLiked(postId, userId);

        if (alreadyLiked) {
            postRepo.removeLike(postId, userId);
            postRepo.decrementLikeCount(postId);
        } else {
            postRepo.addLike(postId, userId);
            postRepo.incrementLikeCount(postId);
        }
    }

}