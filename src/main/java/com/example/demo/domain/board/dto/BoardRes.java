package com.example.demo.domain.board.dto;

public record BoardRes(
        String boardCode,
        String boardName,
        boolean isActive
) {}
