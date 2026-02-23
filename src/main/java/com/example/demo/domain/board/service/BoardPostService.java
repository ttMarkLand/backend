package com.example.demo.domain.board.service;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.board.dto.BoardDtos.*;
import com.example.demo.domain.board.entity.Post;
import com.example.demo.domain.board.repository.PostRepository;
import com.example.demo.domain.board.repository.PostTagNativeRepository;
import com.example.demo.domain.board.repository.TagRepository;
import com.example.demo.domain.tag.entity.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class BoardPostService {

    private final BoardResolverService boardResolverService;
    private final BoardStatusService boardStatusService;

    private final PostRepository postRepository;
    private final TagRepository tagRepository;
    private final PostTagNativeRepository postTagNativeRepository;

    private final PostAttachmentService postAttachmentService;

    @Transactional(readOnly = true)
    public Page<PostListItemRes> search(String boardCode, String statusCode, String tagKey, String q, Pageable pageable) {
        Long boardId = boardResolverService.getBoardId(boardCode);

        if ("FREE".equals(boardCode)) {
            statusCode = null;
        }

        Long tagId = null;
        if (tagKey != null && !tagKey.isBlank()) {
            tagId = tagRepository.findByTagKey(tagKey.trim())
                    .map(Tag::getTagId)
                    .orElse(-1L);
            if (tagId == -1L) return Page.empty(pageable);
        }

        return postRepository.search(boardId,null, statusCode, tagId, q, pageable);
    }

    @Transactional(readOnly = true)
    public PostDetailRes getDetail(String boardCode, Long postId) {
        Long boardId = boardResolverService.getBoardId(boardCode);

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "post not found: " + postId));

        if (!Objects.equals(post.getBoardId(), boardId)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "post.board mismatch");
        }
        if (post.getDeletedAt() != null) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "post deleted");
        }

        List<Long> tagIds = postTagNativeRepository.findTagIdsByPostId(postId);
        List<TagRes> tags = tagIds.isEmpty() ? List.of() :
                tagRepository.findAllById(tagIds).stream()
                        .map(t -> new TagRes(t.getTagId(), t.getName(), t.getTagKey()))
                        .toList();

        List<AttachmentRes> attachments = postAttachmentService.findAttachments(postId);

        return new PostDetailRes(
                post.getId(),
                boardCode,
                post.getStatusCode(),
                post.getAuthorId(),
                post.getAuthor().getNickname(),
                post.getTitle(),
                post.getContent(),
                post.getCreatedAt(),
                post.getUpdatedAt(),
                post.getViewCount(),
                post.getLikeCount(),
                post.getCommentCount(),
                post.getAnswerCount(),
                post.getAcceptedCommentId(),
                tags,
                attachments
        );
    }

    @Transactional
    public Long create(String boardCode, PostCreateReq req, Long authorId) {
        Long boardId = boardResolverService.getBoardId(boardCode);

        String statusCode = (req.statusCode() == null || req.statusCode().isBlank())
                ? boardStatusService.getDefaultStatusCode(boardId)
                : req.statusCode().trim();

        if ("FREE".equals(boardCode)) {
            statusCode = boardStatusService.getDefaultStatusCode(boardId);
        }

        boardStatusService.validateStatusCode(boardId, statusCode);

        Post post = Post.builder()
                .boardId(boardId)
                .statusCode(statusCode)
                .authorId(authorId)
                .title(req.title())
                .content(req.content())
                .build();

        Post saved = postRepository.save(post);

        syncTags(saved.getId(), req.tags());
        postAttachmentService.attachToPost(saved.getId(), authorId, req.attachmentIds());

        return saved.getId();
    }

    @Transactional
    public void update(String boardCode, Long postId, PostUpdateReq req, Long userId) {
        Long boardId = boardResolverService.getBoardId(boardCode);

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "post not found"));

        if (!Objects.equals(post.getBoardId(), boardId)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "post.board mismatch");
        }
        if (post.getDeletedAt() != null) {
            throw new BusinessException(ErrorCode.CONFLICT, "post deleted");
        }
        if (!Objects.equals(post.getAuthorId(), userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "only author can update");
        }

        post.setTitle(req.title());
        post.setContent(req.content());
        post.setUpdatedAt(LocalDateTime.now());

        syncTags(postId, req.tags());
        postAttachmentService.attachToPost(postId, userId, req.attachmentIds());
    }

    @Transactional
    public void softDelete(String boardCode, Long postId, Long userId) {
        Long boardId = boardResolverService.getBoardId(boardCode);

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "post not found"));

        if (!Objects.equals(post.getBoardId(), boardId)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "post.board mismatch");
        }
        if (!Objects.equals(post.getAuthorId(), userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "only author can delete");
        }
        if (post.getDeletedAt() != null) return;

        // 게시글 삭제 시 첨부(S3 포함) 같이 삭제
        postAttachmentService.deleteAllByPostId(postId);

        post.setDeletedAt(LocalDateTime.now());
    }

    @Transactional
    public void updateStatus(String boardCode, Long postId, String statusCode, Long userId) {
        if (!("PROJECT_RECRUIT".equals(boardCode) || "STUDY".equals(boardCode))) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "status change only allowed for recruit boards");
        }

        Long boardId = boardResolverService.getBoardId(boardCode);

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "post not found"));

        if (!Objects.equals(post.getBoardId(), boardId)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "post.board mismatch");
        }
        if (!Objects.equals(post.getAuthorId(), userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "only author can change status");
        }

        boardStatusService.validateStatusCode(boardId, statusCode);
        post.setStatusCode(statusCode);
        post.setUpdatedAt(LocalDateTime.now());
    }

    private void syncTags(Long postId, List<String> tags) {
        postTagNativeRepository.deleteByPostId(postId);

        if (tags == null || tags.isEmpty()) return;

        List<String> normalized = tags.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .map(this::normalizeTagKey)
                .distinct()
                .toList();

        for (String tagKey : normalized) {
            Tag tag = tagRepository.findByTagKey(tagKey).orElseGet(() ->
                    tagRepository.save(Tag.create(tagKey, tagKey))
            );
            postTagNativeRepository.insert(postId, tag.getTagId());
        }
    }

    private String normalizeTagKey(String raw) {
        String s = raw.trim().toLowerCase(Locale.ROOT);
        s = s.replaceAll("[^a-z0-9가-힣\\-_ ]", "");
        s = s.replaceAll("\\s+", "-");
        if (s.length() > 60) s = s.substring(0, 60);
        return s;
    }
}