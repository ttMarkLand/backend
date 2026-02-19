package com.example.demo.domain.board.repository;

import com.example.demo.domain.board.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Arrays;

public interface CommentRepository extends JpaRepository<Comment, Long>, CommentRepositoryCustom {
    Arrays findByPostIdAndDeletedAtIsNull(Long postId);
}