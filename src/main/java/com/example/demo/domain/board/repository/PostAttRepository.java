package com.example.demo.domain.board.repository;

import com.example.demo.domain.board.entity.PostAtt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface PostAttRepository extends JpaRepository<PostAtt, Long> {
    List<PostAtt> findByPostIdOrderBySortOrderAsc(Long postId);

    @Query("""
  select p.id from PostAtt p
  where p.isTemp = true
    and p.createdAt < :cutoff
""")
    List<Long> findExpiredTempIds(@Param("cutoff") LocalDateTime cutoff);
}