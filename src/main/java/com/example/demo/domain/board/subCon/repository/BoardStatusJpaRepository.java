package com.example.demo.domain.board.subCon.repository;

import com.example.demo.domain.board.entity.BoardStatus;
import com.example.demo.domain.board.entity.BoardStatus.BoardStatusId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface BoardStatusJpaRepository extends JpaRepository<BoardStatus, BoardStatusId> {

    @Query("select bs.statusCode from BoardStatus bs where bs.boardId = :boardId and bs.isDefault = true")
    Optional<String> findDefaultStatusCode(@Param("boardId") Long boardId);
}
