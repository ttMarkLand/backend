package com.example.demo.domain.board.repository;

import com.example.demo.domain.board.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostRepository extends JpaRepository<Post, Long>, PostRepositoryCustom {
    @EntityGraph(attributePaths = {"board"})
    @Query("SELECT p FROM Post p " +
            "WHERE p.authorId = :authorId " +
            "AND p.deletedAt IS NULL " +
            "AND (:boardId IS NULL " +
            "OR p.boardId = :boardId) " +
            "ORDER BY p.createdAt DESC")
    Page<Post> findMyPosts(@Param("authorId") Long authorId, @Param("boardId") Long boardId, Pageable pageable);
}