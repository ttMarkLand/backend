package com.example.demo.domain.board.repository;

import com.example.demo.domain.board.entity.BoardStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BoardStatusRepository extends JpaRepository<BoardStatus, BoardStatus.BoardStatusId> {
    List<BoardStatus> findByBoardIdOrderBySortOrderAsc(Long boardId);
}