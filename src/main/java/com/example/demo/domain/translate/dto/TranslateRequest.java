package com.example.demo.domain.translate.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class TranslateRequest {

    @NotBlank
    @Size(max = 10_000)
    private String text;

    @NotBlank
    @Size(min = 2, max = 10)
    private String targetLang;

    @Size(min = 2, max = 10)
    private String sourceLang;
}
