package com.example.demo.domain.board.subCon.repository;

import com.example.demo.domain.board.entity.Post;

import java.util.List;
import java.util.Optional;

public interface PostRepositoryPort {

    Post save(Post post);

    Optional<Post> findActiveById(Long postId);

    SearchResult searchActive(Long boardId, String q, int page, int size);

    void softDelete(Long postId);

    void incrementViewCount(Long postId);

    record SearchResult(
            List<Post> items,
            long totalElements
    ) {
    }
}
