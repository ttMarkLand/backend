package com.example.demo.domain.board.repository;

import com.example.demo.domain.board.dto.BoardDtos.PopularTagItemRes;
import com.example.demo.domain.tag.entity.Tag;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.*;

import static com.example.demo.domain.board.entity.QPost.post;
import static com.example.demo.domain.board.entity.QPostTag.postTag;

@Repository
@RequiredArgsConstructor
public class BoardTagStatsRepository {

    private final JPAQueryFactory queryFactory;
    private final TagRepository tagRepository;

    public List<PopularTagItemRes> findPopularTags(Long boardId, LocalDateTime from, LocalDateTime to, int limit) {

        // 1) tag_id + count만 집계 (조인 최소화)
        List<com.querydsl.core.Tuple> tuples = queryFactory
                .select(postTag.tagId, postTag.tagId.count())
                .from(postTag)
                .join(post).on(post.id.eq(postTag.postId))
                .where(
                        post.boardId.eq(boardId),
                        post.deletedAt.isNull(),
                        post.createdAt.goe(from),
                        post.createdAt.lt(to)
                )
                .groupBy(postTag.tagId)
                .orderBy(postTag.tagId.count().desc())
                .limit(limit)
                .fetch();

        if (tuples.isEmpty()) return List.of();

        List<Long> tagIds = new ArrayList<>();
        Map<Long, Long> countMap = new HashMap<>();
        for (var t : tuples) {
            Long tagId = t.get(postTag.tagId);
            Long cnt = t.get(postTag.tagId.count());
            if (tagId == null || cnt == null) continue;
            tagIds.add(tagId);
            countMap.put(tagId, cnt);
        }

        // 2) Tag 정보는 IN으로 한 번에
        List<Tag> tags = tagRepository.findAllById(tagIds);
        Map<Long, Tag> tagMap = new HashMap<>();
        for (Tag tg : tags) tagMap.put(tg.getTagId(), tg);

        // 3) count 순서 유지
        List<PopularTagItemRes> res = new ArrayList<>();
        for (Long id : tagIds) {
            Tag tg = tagMap.get(id);
            if (tg == null) continue;
            res.add(new PopularTagItemRes(
                    id,
                    tg.getName(),
                    tg.getTagKey(),
                    countMap.getOrDefault(id, 0L)
            ));
        }
        return res;
    }
}