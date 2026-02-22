package com.example.demo.domain.board.subCon.repository;

import com.example.demo.domain.board.entity.Post;

import java.util.List;
import java.util.Optional;

public interface PostRepositoryPort {

    Post save(Post post);

    Optional<Post> findActiveById(Long postId);

    SearchResult searchActive(Long boardId,String moduleCode, String q, int page, int size);

    void softDelete(Long postId);

    void incrementViewCount(Long postId);

    boolean hasLiked(Long postId, Long userId);

    void removeLike(Long postId, Long userId);

    void decrementLikeCount(Long postId);

    void addLike(Long postId, Long userId);

    void incrementLikeCount(Long postId);

    record SearchResult(
            List<Post> items,
            long totalElements
    ) {
    }
}
