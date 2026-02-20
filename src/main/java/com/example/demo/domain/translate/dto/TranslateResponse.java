package com.example.demo.domain.translate.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TranslateResponse {

    private String translatedText;
    private boolean cached;
    private String provider;
}
