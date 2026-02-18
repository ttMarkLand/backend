package com.example.demo.domain.board.repository;

import com.example.demo.domain.board.dto.BoardDtos.CommentItemRes;
import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;

import java.util.List;

import static com.example.demo.domain.board.entity.QComment.comment;
import static com.example.demo.domain.user.entity.QUser.user;

@RequiredArgsConstructor
public class CommentRepositoryImpl implements CommentRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    @Override
    public List<CommentItemRes> findListByPostId(Long postId) {
        return queryFactory
                .select(Projections.constructor(
                        CommentItemRes.class,
                        comment.commentId,
                        comment.authorId,
                        user.nickname,
                        comment.parentCommentId,
                        comment.content,
                        comment.isAnswer,
                        comment.createdAt,
                        comment.deletedAt
                ))
                .from(comment)
                .join(user).on(user.id.eq(comment.authorId))
                .where(
                        comment.postId.eq(postId)
                )
                .orderBy(comment.createdAt.asc())
                .fetch();
    }
}