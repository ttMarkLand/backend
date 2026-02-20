package com.example.demo.domain.translate.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "translation_cache")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class TranslationCache {

    @Id
    @Column(name = "cache_key", length = 128)
    private String cacheKey;

    @Column(name = "translated_text", columnDefinition = "TEXT", nullable = false)
    private String translatedText;

    @Column(name = "source_lang", length = 10)
    private String sourceLang;

    @Column(name = "target_lang", length = 10, nullable = false)
    private String targetLang;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public static TranslationCache of(String cacheKey, String translatedText, String sourceLang, String targetLang) {
        return TranslationCache.builder()
                .cacheKey(cacheKey)
                .translatedText(translatedText)
                .sourceLang(sourceLang)
                .targetLang(targetLang)
                .createdAt(Instant.now())
                .build();
    }
}
