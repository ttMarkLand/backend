package com.example.demo.domain.board.repository;

import com.example.demo.domain.board.dto.BoardDtos.CommentItemRes;

import java.util.List;

public interface CommentRepositoryCustom {
    List<CommentItemRes> findListByPostId(Long postId);
}