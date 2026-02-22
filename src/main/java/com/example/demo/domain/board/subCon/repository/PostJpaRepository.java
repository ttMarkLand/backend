package com.example.demo.domain.board.subCon.repository;

import com.example.demo.domain.board.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PostJpaRepository extends JpaRepository<Post, Long> {

  @Query("select p from Post p where p.id = :id and p.deletedAt is null")
  Optional<Post> findActiveById(@Param("id") Long id);

  // order by 제거 (PostRepositoryAdapter의 PageRequest.of 내에서 정렬을 주입함)
  @Query("""
      select p
      from Post p
      left join Board b on p.boardId = b.id
      where p.deletedAt is null
        and (:boardId is null or p.boardId = :boardId)
        and (:moduleCode is null or :moduleCode = '' or b.moduleCode = :moduleCode)
        and (
             :q is null or :q = '' or
             lower(p.title) like lower(concat('%', :q, '%')) or
             p.content like concat('%', :q, '%')
        )
      """)
  Page<Post> searchActive(@Param("boardId") Long boardId,
      @Param("moduleCode") String moduleCode, // ✅ 모듈 코드 추가
      @Param("q") String q,
      Pageable pageable);

  @Modifying
  @Query("update Post p set p.deletedAt = CURRENT_TIMESTAMP where p.id = :id and p.deletedAt is null")
  int softDelete(@Param("id") Long id);

  @Modifying
  @Query("update Post p set p.viewCount = p.viewCount + 1 where p.id = :id and p.deletedAt is null")
  int incrementViewCount(@Param("id") Long id);

  @Modifying
  @Query("UPDATE Post p SET p.likeCount = p.likeCount + 1 WHERE p.id = :postId AND p.deletedAt IS NULL")
  int incrementLikeCount(Long postId);

  @Modifying
  @Query("UPDATE Post p SET p.likeCount = p.likeCount - 1 WHERE p.id = :postId AND p.deletedAt IS NULL AND p.likeCount > 0")
  int decrementLikeCount(Long postId);

  // ===== 대시보드 통계 쿼리 =====

  /**
   * 서브커뮤니티 게시판별 통계 조회
   * 반환: [boardId, boardCode, boardName, postCount, totalViewCount,
   * totalLikeCount]
   */
  @Query("""
          select p.boardId, b.boardCode, b.boardName,
                 count(p), coalesce(sum(p.viewCount), 0), coalesce(sum(p.likeCount), 0)
          from Post p
          join Board b on b.id = p.boardId
          where p.deletedAt is null
            and b.moduleCode = 'SUBCOMMUNITY'
            and b.isActive = true
          group by p.boardId, b.boardCode, b.boardName
          order by count(p) desc
      """)
  List<Object[]> findBoardStats();

  /**
   * 서브커뮤니티 인기글 TOP N (좋아요 내림차순, 동률이면 조회수)
   * author join fetch로 닉네임 함께 조회
   */
  @Query("""
          select p from Post p
          join fetch p.author
          join Board b on b.id = p.boardId
          where p.deletedAt is null
            and b.moduleCode = 'SUBCOMMUNITY'
          order by p.likeCount desc, p.viewCount desc
      """)
  List<Post> findHotPosts(Pageable pageable);

}
