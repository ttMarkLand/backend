package com.example.demo.domain.board.subCon.service;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.board.subCon.dto.CommentCreateReq;
import com.example.demo.domain.board.subCon.dto.CommentRes;
import com.example.demo.domain.board.entity.Comment;
import com.example.demo.domain.board.entity.Post;
import com.example.demo.domain.board.repository.CommentRepository;
import com.example.demo.domain.board.subCon.repository.PostJpaRepository;
import com.example.demo.domain.board.subCon.AuthorLookupPort;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.example.demo.domain.board.entity.QComment.comment;
import static com.example.demo.domain.board.entity.QPost.post;

@Service
@RequiredArgsConstructor
public class SubCommentService {

    private final BoardLookupService boardLookupService;
    private final CommentRepository commentRepository;
    private final PostJpaRepository postRepository;
    private final JPAQueryFactory queryFactory;
    private final AuthorLookupPort authorLookup; // 닉네임 조회를 위해 추가

    // 1. 댓글 목록 조회
    @Transactional(readOnly = true)
    public List<CommentRes> getComments(String boardCode, Long postId) {
        Long boardId = boardLookupService.getActiveByCodeOrThrow(boardCode).getId();

        Post p = postRepository.findActiveById(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "게시글을 찾을 수 없습니다."));

        if (!Objects.equals(p.getBoardId(), boardId)) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "게시글과 게시판 정보가 일치하지 않습니다.");
        }

        // 삭제되지 않은 댓글만 조회하여 새 DTO 규격으로 변환
        // (findByPostIdAndDeletedAtIsNull 등 기존 메서드명에 맞게 호출)
        return commentRepository.findListByPostId(postId).stream()
                .filter(c -> c.deletedAt() == null) // Soft Delete된 항목 제외
                .map(c -> {
                    // 1. 기존 DTO에 닉네임이 있으면 그대로 사용, 없으면 룩업 포트로 조회
                    String nickname = (c.authorNickname() != null && !c.authorNickname().isBlank())
                            ? c.authorNickname()
                            : authorLookup.findDisplayNameById(c.authorId()).orElse("알 수 없음");

                    return new CommentRes(
                            c.commentId(),         // 레코드는 필드명을 그대로 메서드처럼 사용합니다.
                            postId,                // 2. 파라미터로 넘어온 postId를 그대로 삽입
                            c.authorId(),
                            c.parentCommentId(),
                            c.content(),
                            c.isAnswer() != null && c.isAnswer(),
                            c.createdAt(),
                            c.deletedAt(),
                            new CommentRes.AuthorInfo(
                                    c.authorId(),
                                    nickname,
                                    null           // 아바타 URL 필요 시 추가
                            )
                    );
                }).collect(Collectors.toList());
    }

    // 2. 댓글 작성
    @Transactional
    public Long createComment(String boardCode, Long postId, Long userId, CommentCreateReq req) {
        Long boardId = boardLookupService.getActiveByCodeOrThrow(boardCode).getId();

        Post p = postRepository.findActiveById(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "게시글을 찾을 수 없습니다."));

        if (!Objects.equals(p.getBoardId(), boardId)) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "게시글과 게시판 정보가 일치하지 않습니다.");
        }

        boolean isAnswer = false;

        // Setter 방식으로 댓글 엔티티 생성
        Comment c = new Comment();
        c.setPostId(postId);
        c.setAuthorId(userId);
        c.setParentCommentId(req.parentCommentId());
        c.setContent(req.content());
        c.setIsAnswer(isAnswer);

        Comment saved = commentRepository.save(c);

        // 댓글 수 1 증가
        queryFactory.update(post)
                .set(post.commentCount, post.commentCount.add(1))
                .where(post.id.eq(postId))
                .execute();

        if ("QNA".equals(boardCode) && isAnswer) {
            refreshQnaAnswerStatus(postId);
        }

        return saved.getCommentId();
    }

    // 3. 댓글 삭제 (Soft Delete)
    @Transactional
    public void deleteComment(String boardCode, Long postId, Long commentId, Long userId) {
        Long boardId = boardLookupService.getActiveByCodeOrThrow(boardCode).getId();

        Post p = postRepository.findActiveById(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "게시글을 찾을 수 없습니다."));

        if (!Objects.equals(p.getBoardId(), boardId)) {
            throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "게시글과 게시판 정보가 일치하지 않습니다.");
        }

        Comment c = commentRepository.findById(commentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "댓글을 찾을 수 없습니다."));

        if (!Objects.equals(c.getPostId(), postId)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "해당 게시글의 댓글이 아닙니다.");
        }
        if (!Objects.equals(c.getAuthorId(), userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "작성자만 삭제할 수 있습니다.");
        }
        if (c.getDeletedAt() != null) return;

        c.setDeletedAt(LocalDateTime.now());

        // 댓글 수 1 감소
        queryFactory.update(post)
                .set(post.commentCount, post.commentCount.add(-1))
                .where(post.id.eq(postId))
                .execute();

        if ("QNA".equals(boardCode) && Boolean.TRUE.equals(c.getIsAnswer())) {
            refreshQnaAnswerStatus(postId);
        }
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