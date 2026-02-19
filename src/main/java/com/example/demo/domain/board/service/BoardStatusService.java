package com.example.demo.domain.board.service;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.board.dto.BoardDtos.BoardStatusItemRes;
import com.example.demo.domain.board.dto.BoardDtos.BoardStatusesRes;
import com.example.demo.domain.board.entity.BoardStatus;
import com.example.demo.domain.board.repository.BoardStatusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BoardStatusService {

    private final BoardStatusRepository boardStatusRepository;
    private final BoardResolverService boardResolverService;

    public BoardStatusesRes getStatuses(String boardCode) {
        Long boardId = boardResolverService.getBoardId(boardCode);
        List<BoardStatusItemRes> items = getStatusesByBoardId(boardId).stream()
                .map(s -> new BoardStatusItemRes(
                        s.getStatusCode(),
                        s.getLabel(),
                        s.getSortOrder(),
                        s.getIsFilterable(),
                        s.getIsDefault()
                ))
                .toList();
        return new BoardStatusesRes(boardCode, items);
    }

    @Cacheable(cacheNames = "boardStatusesByBoardId", key = "#boardId")
    public List<BoardStatus> getStatusesByBoardId(Long boardId) {
        return boardStatusRepository.findByBoardIdOrderBySortOrderAsc(boardId);
    }

    public String getDefaultStatusCode(Long boardId) {
        List<BoardStatus> list = getStatusesByBoardId(boardId);
        return list.stream()
                .filter(s -> Boolean.TRUE.equals(s.getIsDefault()))
                .findFirst()
                .orElseThrow(() -> new BusinessException(ErrorCode.CONFLICT, "board_status default not found: boardId=" + boardId))
                .getStatusCode();
    }

    public void validateStatusCode(Long boardId, String statusCode) {
        if (statusCode == null || statusCode.isBlank()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "statusCode is blank");
        }
        boolean ok = getStatusesByBoardId(boardId).stream()
                .anyMatch(s -> s.getStatusCode().equals(statusCode));
        if (!ok) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "invalid statusCode for boardId=" + boardId + ": " + statusCode);
        }
    }

    public boolean isFilterable(Long boardId, String statusCode) {
        return getStatusesByBoardId(boardId).stream()
                .filter(s -> s.getStatusCode().equals(statusCode))
                .findFirst()
                .map(BoardStatus::getIsFilterable)
                .orElse(false);
    }
}