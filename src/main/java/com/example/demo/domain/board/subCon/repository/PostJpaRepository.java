package com.example.demo.domain.board.subCon.repository;

import com.example.demo.domain.board.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PostJpaRepository extends JpaRepository<Post, Long> {

    @Query("select p from Post p where p.id = :id and p.deletedAt is null")
    Optional<Post> findActiveById(@Param("id") Long id);

    // order by 제거 (PostRepositoryAdapter의 PageRequest.of 내에서 정렬을 주입함)
    @Query("""
            select p
            from Post p
            where p.boardId = :boardId
              and p.deletedAt is null
              and (
                   :q is null or :q = '' or
                   lower(p.title) like lower(concat('%', :q, '%')) or
                   p.content like concat('%', :q, '%')
              )
            """)
    Page<Post> searchActive(@Param("boardId") Long boardId,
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


}
