package com.example.demo.domain.board.service;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.board.dto.BoardDtos.CommentCreateReq;
import com.example.demo.domain.board.dto.BoardDtos.CommentItemRes;
import com.example.demo.domain.board.dto.BoardDtos.CommentUpdateReq;
import com.example.demo.domain.board.entity.Comment;
import com.example.demo.domain.board.entity.Post;
import com.example.demo.domain.board.repository.CommentRepository;
import com.example.demo.domain.board.repository.PostRepository;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import static com.example.demo.domain.board.entity.QComment.comment;
import static com.example.demo.domain.board.entity.QPost.post;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final BoardResolverService boardResolverService;
    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final JPAQueryFactory queryFactory;

    @Transactional(readOnly = true)
    public List<CommentItemRes> list(String boardCode, Long postId) {
        Long boardId = boardResolverService.getBoardId(boardCode);

        Post p = postRepository.findById(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "post not found"));

        if (!Objects.equals(p.getBoardId(), boardId) || p.getDeletedAt() != null) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "post not found");
        }

        return commentRepository.findListByPostId(postId);
    }

    @Transactional
    public Long create(String boardCode, Long postId, CommentCreateReq req, Long userId) {
        Long boardId = boardResolverService.getBoardId(boardCode);

        Post p = postRepository.findById(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "post not found"));

        if (!Objects.equals(p.getBoardId(), boardId) || p.getDeletedAt() != null) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "post not found");
        }

        boolean isAnswer = Boolean.TRUE.equals(req.isAnswer()) && "QNA".equals(boardCode);

        Comment c = Comment.create(postId, userId, req.parentCommentId(), req.content(), isAnswer);
        Comment saved = commentRepository.save(c);

        // comment_count는 증감 대신 재계산으로 정합성 유지
        refreshCommentCount(postId);

        // QNA면 answerCount/status 재계산(정합성 우선)
        if ("QNA".equals(boardCode) && isAnswer) {
            refreshQnaAnswerStatus(postId);
        }

        return saved.getCommentId();
    }

    @Transactional
    public void update(String boardCode, Long postId, Long commentId, CommentUpdateReq req, Long userId) {
        Long boardId = boardResolverService.getBoardId(boardCode);

        Post p = postRepository.findById(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "post not found"));

        if (!Objects.equals(p.getBoardId(), boardId) || p.getDeletedAt() != null) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "post not found");
        }

        Comment c = commentRepository.findById(commentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "comment not found"));

        if (!Objects.equals(c.getPostId(), postId)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "comment.post mismatch");
        }
        if (!Objects.equals(c.getAuthorId(), userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "only author can update");
        }
        if (c.getDeletedAt() != null) {
            throw new BusinessException(ErrorCode.CONFLICT, "comment deleted");
        }

        String content = (req.content() == null) ? "" : req.content().trim();
        if (content.isBlank()) throw new BusinessException(ErrorCode.BAD_REQUEST, "content is blank");

        c.setContent(content);
        // commentCount 변화 없음
    }

    @Transactional
    public void delete(String boardCode, Long postId, Long commentId, Long userId) {
        Long boardId = boardResolverService.getBoardId(boardCode);

        Post p = postRepository.findById(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "post not found"));

        if (!Objects.equals(p.getBoardId(), boardId) || p.getDeletedAt() != null) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "post not found");
        }

        Comment c = commentRepository.findById(commentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "comment not found"));

        if (!Objects.equals(c.getPostId(), postId)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "comment.post mismatch");
        }
        if (!Objects.equals(c.getAuthorId(), userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "only author can delete");
        }
        if (c.getDeletedAt() != null) return;

        c.setDeletedAt(LocalDateTime.now());

        // comment_count는 증감 대신 재계산으로 정합성 유지
        refreshCommentCount(postId);

        if ("QNA".equals(boardCode) && Boolean.TRUE.equals(c.getIsAnswer())) {
            refreshQnaAnswerStatus(postId);
        }
    }

    private void refreshCommentCount(Long postId) {
        Long cnt = queryFactory
                .select(comment.commentId.count())
                .from(comment)
                .where(
                        comment.postId.eq(postId),
                        comment.deletedAt.isNull()
                )
                .fetchOne();

        long c = (cnt == null) ? 0 : cnt;

        queryFactory.update(post)
                .set(post.commentCount, (int) c)
                .where(post.id.eq(postId))
                .execute();
    }

    private void refreshQnaAnswerStatus(Long postId) {
        Long cnt = queryFactory
                .select(comment.commentId.count())
                .from(comment)
                .where(
                        comment.postId.eq(postId),
                        comment.deletedAt.isNull(),
                        comment.isAnswer.isTrue()
                )
                .fetchOne();

        long answerCount = (cnt == null) ? 0 : cnt;

        queryFactory.update(post)
                .set(post.answerCount, (int) answerCount)
                .set(post.statusCode, answerCount > 0 ? "ANSWERED" : "UNANSWERED")
                .where(post.id.eq(postId))
                .execute();
    }
}