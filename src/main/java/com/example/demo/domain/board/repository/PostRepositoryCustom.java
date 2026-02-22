package com.example.demo.domain.board.repository;

import com.example.demo.domain.board.dto.BoardDtos.PostListItemRes;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PostRepositoryCustom {
    Page<PostListItemRes> search(Long boardId, String moduleCode, String statusCode, Long tagId, String q, Pageable pageable);
}