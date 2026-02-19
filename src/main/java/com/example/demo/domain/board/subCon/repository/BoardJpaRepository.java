package com.example.demo.domain.board.subCon.repository;

import com.example.demo.domain.board.entity.Board;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BoardJpaRepository extends JpaRepository<Board, Long> {

    Optional<Board> findByBoardCodeAndIsActiveTrue(String boardCode);

    List<Board> findByIsActiveTrueOrderByIdAsc();

    List<Board> findByModuleCodeAndIsActiveTrueOrderByBoardNameAsc(String moduleCode);
}
