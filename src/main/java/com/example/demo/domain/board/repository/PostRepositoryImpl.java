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
import static com.example.demo.domain.board.entity.QBoard.board; // ✅ Board 추가
import static com.example.demo.domain.board.entity.QPostTag.postTag;
import static com.example.demo.domain.user.entity.QUser.user;

@RequiredArgsConstructor
public class PostRepositoryImpl implements PostRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    @Override
    public Page<PostListItemRes> search(Long boardId, String moduleCode, String statusCode, Long tagId, String q, Pageable pageable) {

        // 1. 기본 조건: 삭제되지 않은 글
        BooleanExpression where = post.deletedAt.isNull();

        // 2. 특정 게시판 필터링 (boardId가 파라미터로 넘어왔을 때만)
        if (boardId != null) {
            where = where.and(post.boardId.eq(boardId));
        }

        // 3. 모듈 코드 필터링 (전체 게시글 조회 시 'SUBCOMMUNITY' 등)
        if (moduleCode != null && !moduleCode.isBlank()) {
            where = where.and(board.moduleCode.eq(moduleCode));
        }

        // 4. 상태 코드 필터링
        if (statusCode != null && !statusCode.isBlank()) {
            where = where.and(post.statusCode.eq(statusCode));
        }

        // 5. 검색어 필터링
        if (q != null && !q.isBlank()) {
            String keyword = q.trim();
            where = where.and(
                    post.title.containsIgnoreCase(keyword)
                            .or(post.content.containsIgnoreCase(keyword))
            );
        }

        // 6. 태그 필터링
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

        // --- 메인 데이터 조회 쿼리 ---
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
                        // 💡 주의: 프론트 라우팅을 위해 BoardDtos.PostListItemRes에 String boardCode 필드를 추가하셨다면
                        // 여기에 `board.code` 를 추가로 넣어주셔야 합니다. (강력 권장)
                ))
                .from(post)
                .join(user).on(user.id.eq(post.authorId))
                // 모듈 코드 필터링 및 프론트엔드 라우팅(게시판 정보)을 위해 Board 조인
                .leftJoin(board).on(board.id.eq(post.boardId))
                .where(where)
                .orderBy(post.createdAt.desc())
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        // --- 토탈 카운트 조회 쿼리 ---
        Long total = queryFactory
                .select(post.id.count())
                .from(post)
                .leftJoin(board).on(board.id.eq(post.boardId)) // 조건에 board.moduleCode가 있으므로 똑같이 조인
                .where(where)
                .fetchOne();

        return new PageImpl<>(rows, pageable, total == null ? 0 : total);
    }
}