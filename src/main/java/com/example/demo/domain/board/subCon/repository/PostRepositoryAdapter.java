package com.example.demo.domain.board.subCon.repository;

import com.example.demo.domain.board.entity.Post;
import com.example.demo.domain.board.subCon.entity.PostLike;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional
public class PostRepositoryAdapter implements PostRepositoryPort {

    private final PostJpaRepository jpa;
    private final PostLikeJpaRepository likeJpa;

    @Override
    public Post save(Post post) {
        return jpa.save(post);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Post> findActiveById(Long postId) {
        return jpa.findActiveById(postId);
    }

    @Override
    @Transactional(readOnly = true)
    public SearchResult searchActive(Long boardId,String moduleCode, String q, int page, int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        var result = jpa.searchActive(boardId,moduleCode, normalize(q), pageable);
        return new SearchResult(result.getContent(), result.getTotalElements());
    }

    @Override
    public void softDelete(Long postId) {
        int updated = jpa.softDelete(postId);
        if (updated == 0) {
            throw new IllegalArgumentException("POST_NOT_FOUND_OR_ALREADY_DELETED");
        }
    }

    @Override
    public void incrementViewCount(Long postId) {
        int updated = jpa.incrementViewCount(postId);
        if (updated == 0) {
            throw new IllegalArgumentException("POST_NOT_FOUND_OR_DELETED");
        }
    }

    // --- ✅ 좋아요(Like) 구현부 ---

    @Override
    @Transactional(readOnly = true)
    public boolean hasLiked(Long postId, Long userId) {
        // 사용자가 해당 게시글에 좋아요를 눌렀는지 확인
        return likeJpa.existsByPostIdAndUserId(postId, userId);
    }

    @Override
    public void addLike(Long postId, Long userId) {
        // 좋아요 기록 저장
        PostLike like = PostLike.builder()
                .postId(postId)
                .userId(userId)
                .build();
        likeJpa.save(like);
    }

    @Override
    public void removeLike(Long postId, Long userId) {
        // 좋아요 기록 삭제
        likeJpa.deleteByPostIdAndUserId(postId, userId);
    }

    @Override
    public void incrementLikeCount(Long postId) {
        // 게시글의 전체 좋아요 수 +1 (Atomic Update)
        int updated = jpa.incrementLikeCount(postId);
        if (updated == 0) {
            throw new IllegalArgumentException("POST_NOT_FOUND_OR_DELETED");
        }
    }

    @Override
    public void decrementLikeCount(Long postId) {
        // 게시글의 전체 좋아요 수 -1 (Atomic Update)
        int updated = jpa.decrementLikeCount(postId);
        if (updated == 0) {
            throw new IllegalArgumentException("POST_NOT_FOUND_OR_DELETED_OR_ZERO_LIKE");
        }
    }

    private String normalize(String q) {
        if (q == null) return null;
        String trimmed = q.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
