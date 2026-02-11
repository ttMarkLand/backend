package com.example.demo.domain.board.dto;

public record BoardRes(
        Long id,
        String boardCode,
        String boardName,
        boolean isActive
) {
}
