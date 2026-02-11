package com.example.demo.domain.board.subCon.controller;

import com.example.demo.domain.board.dto.BoardRes;
import com.example.demo.domain.board.subCon.repository.BoardJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/subcommunity/boards")
public class CommunityBoardController {

    private final BoardJpaRepository boardJpaRepository;

    @GetMapping
    public List<BoardRes> listBoards() {
        return boardJpaRepository.findByIsActiveTrueOrderByIdAsc().stream()
                .map(b -> new BoardRes(b.getId(), b.getBoardCode(), b.getBoardName(), Boolean.TRUE.equals(b.getIsActive())))
                .toList();
    }
}
