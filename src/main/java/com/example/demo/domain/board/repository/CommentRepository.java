package com.example.demo.domain.board.repository;

import com.example.demo.domain.board.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Arrays;
import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long>, CommentRepositoryCustom {
    List<Comment> findByPostIdAndDeletedAtIsNull(Long postId);

    @EntityGraph(attributePaths = {"post"})
    @Query("SELECT c FROM Comment c" +
            " WHERE c.authorId = :authorId " +
            "AND c.deletedAt IS NULL" +
            " AND (:boardId IS NULL" +
            " OR c.post.boardId = :boardId" +
            ") " +
            "ORDER BY c.createdAt DESC")
    Page<Comment> findMyComments(@Param("authorId") Long authorId, @Param("boardId") Long boardId, Pageable pageable);
}