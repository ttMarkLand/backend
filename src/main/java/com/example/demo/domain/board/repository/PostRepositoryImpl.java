package com.example.demo.domain.board.repository;

import com.example.demo.domain.board.dto.BoardDtos.PostListItemRes;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;

import java.util.List;

import static com.example.demo.domain.board.entity.QPost.post;
import static com.example.demo.domain.board.entity.QPostTag.postTag;
import static com.example.demo.domain.user.entity.QUser.user;

@RequiredArgsConstructor
public class PostRepositoryImpl implements PostRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    @Override
    public Page<PostListItemRes> search(Long boardId, String statusCode, Long tagId, String q, Pageable pageable) {

        BooleanExpression where = post.boardId.eq(boardId)
                .and(post.deletedAt.isNull());

        if (statusCode != null && !statusCode.isBlank()) {
            where = where.and(post.statusCode.eq(statusCode));
        }

        if (q != null && !q.isBlank()) {
            String keyword = q.trim();
            where = where.and(
                    post.title.containsIgnoreCase(keyword)
                            .or(post.content.containsIgnoreCase(keyword))
            );
        }

        if (tagId != null) {
            where = where.and(
                    JPAExpressions.selectOne()
                            .from(postTag)
                            .where(
                                    postTag.postId.eq(post.id),
                                    postTag.tagId.eq(tagId)
                            )
                            .exists()
            );
        }

        List<PostListItemRes> rows = queryFactory
                .select(Projections.constructor(
                        PostListItemRes.class,
                        post.id,
                        post.title,
                        post.authorId,
                        user.nickname,
                        post.statusCode,
                        post.createdAt,
                        post.viewCount,
                        post.likeCount,
                        post.commentCount,
                        post.answerCount
                ))
                .from(post)
                .join(user).on(user.id.eq(post.authorId))
                .where(where)
                .orderBy(post.createdAt.desc())
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        Long total = queryFactory
                .select(post.id.count())
                .from(post)
                .where(where)
                .fetchOne();

        return new PageImpl<>(rows, pageable, total == null ? 0 : total);
    }
}