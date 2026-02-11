package com.example.demo.domain.board.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PostCreateReq(
        @NotBlank @Size(max = 200) String title,
        @NotBlank String content
) {}
