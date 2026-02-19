package com.example.demo.domain.board.subCon.service;

import com.example.demo.domain.board.entity.Post;
import com.example.demo.domain.board.subCon.AuthorLookupPort;
import com.example.demo.domain.board.subCon.PostUseCase;
import com.example.demo.domain.board.subCon.repository.PostRepositoryPort;
import lombok.RequiredArgsConstructor;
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
    public PostDetail get(Long postId, boolean increaseView) {
        if (increaseView) {
            postRepo.incrementViewCount(postId);
        }

        Post post = postRepo.findActiveById(postId)
                .orElseThrow(() -> new IllegalArgumentException("POST_NOT_FOUND"));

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
                post.getUpdatedAt()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PostPageResult search(PostSearchQuery query) {
        int size = Math.max(1, query.size());
        int page = Math.max(0, query.page());

        var result = postRepo.searchActive(query.boardId(), query.q(), page, size);

        List<PostSummary> items = result.items().stream().map(p -> {
            String authorName = authorLookup.findDisplayNameById(p.getAuthorId()).orElse("알 수 없음");
            return new PostSummary(
                    p.getId(),
                    p.getBoardId(),
                    p.getTitle(),
                    authorName,
                    p.getViewCount(),
                    p.getCommentCount(),
                    p.getCreatedAt()
            );
        }).toList();

        return new PostPageResult(items, page, size, result.totalElements());
    }

    @Override
    public void update(Long postId, Long requesterUserId, PostUpdateCommand cmd) {
        Post post = postRepo.findActiveById(postId)
                .orElseThrow(() -> new IllegalArgumentException("POST_NOT_FOUND"));

        if (!post.getAuthorId().equals(requesterUserId)) {
            throw new IllegalArgumentException("FORBIDDEN");
        }

        post.setTitle(cmd.title());
        post.setContent(cmd.content());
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
}
