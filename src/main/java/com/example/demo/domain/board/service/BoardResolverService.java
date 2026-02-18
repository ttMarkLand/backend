package com.example.demo.domain.board.service;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.board.entity.Board;
import com.example.demo.domain.board.repository.BoardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BoardResolverService {

    private final BoardRepository boardRepository;

    @Cacheable(cacheNames = "boardIdByCode", key = "#boardCode")
    public Long getBoardId(String boardCode) {
        Board board = boardRepository.findByBoardCode(boardCode)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "board not found: " + boardCode));
        if (!Boolean.TRUE.equals(board.getIsActive())) {
            throw new BusinessException(ErrorCode.CONFLICT, "board is inactive: " + boardCode);
        }
        return board.getId();
    }
}