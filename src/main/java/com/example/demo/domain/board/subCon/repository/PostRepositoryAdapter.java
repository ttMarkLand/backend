package com.example.demo.domain.board.subCon.repository;

import com.example.demo.domain.board.entity.Post;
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
    public SearchResult searchActive(Long boardId, String q, int page, int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        var result = jpa.searchActive(boardId, normalize(q), pageable);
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

    private String normalize(String q) {
        if (q == null) return null;
        String trimmed = q.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
