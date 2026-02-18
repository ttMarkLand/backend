package com.example.demo.domain.mentoring.repository;

import com.example.demo.base.enums.MentoringCommunityCategory;
import com.example.demo.domain.mentoring.entity.MentoringCommunityPost;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MentoringCommunityPostRepository extends JpaRepository<MentoringCommunityPost, Long> {

    /**
     * 목록 조회 (필터/검색)
     *
     * - mentoringPostId: 특정 멘토링(토픽) 커뮤니티만 조회 (null이면 전체)
     * - category: 탭별(공지/QNA/자유/후기) 필터 (null이면 전체)
     * - q: 제목/내용 검색 (null/blank면 검색 생략)
     *
     * 정렬은 Pageable의 Sort로 처리:
     * - 최신순: Sort.by(DESC, "createdAt")
     * - 인기순(임시): Sort.by(DESC, "likeCount").and(DESC, "commentCount").and(DESC, "createdAt")
     */
    @Query("""
        select p
        from MentoringCommunityPost p
        where (:mentoringPostId is null or p.mentoringPostId = :mentoringPostId)
          and (:category is null or p.category = :category)
          and (
                :q is null or :q = '' or
                lower(p.title) like lower(concat('%', :q, '%')) or
                lower(p.content) like lower(concat('%', :q, '%'))
          )
        """)
    Page<MentoringCommunityPost> search(
            @Param("mentoringPostId") Long mentoringPostId,
            @Param("category") MentoringCommunityCategory category,
            @Param("q") String q,
            Pageable pageable
    );

    /**
     * 공지/가이드 상단 고정용(옵션)
     * - 프론트에서 NOTICE 탭을 별도 처리하거나, pinned만 따로 노출하고 싶을 때 사용
     */
    Page<MentoringCommunityPost> findByCategoryAndIsPinnedTrue(MentoringCommunityCategory category, Pageable pageable);
}
