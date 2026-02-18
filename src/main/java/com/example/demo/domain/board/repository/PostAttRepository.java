package com.example.demo.domain.board.repository;

import com.example.demo.domain.board.entity.PostAtt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PostAttRepository extends JpaRepository<PostAtt, Long> {
    List<PostAtt> findByPostIdOrderBySortOrderAsc(Long postId);
}