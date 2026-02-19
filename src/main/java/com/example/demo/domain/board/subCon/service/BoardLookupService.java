package com.example.demo.domain.board.subCon.service;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.board.dto.BoardRes;
import com.example.demo.domain.board.entity.Board;
import com.example.demo.domain.board.subCon.repository.BoardJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BoardLookupService {

    private final BoardJpaRepository boardJpaRepository;

    public Board getActiveByCodeOrThrow(String boardCode) {
        String normalized = normalize(boardCode);
        return boardJpaRepository.findByBoardCodeAndIsActiveTrue(normalized)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND));
    }

    private String normalize(String boardCode) {
        if (boardCode == null) return "";
        return boardCode.trim().toLowerCase();
    }


    public List<Board> FilterModule() {
        return boardJpaRepository.findByModuleCodeAndIsActiveTrueOrderByBoardNameAsc("SUBCOMMUNITY");
    }

}
