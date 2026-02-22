package com.example.demo.base.wordApi.dto;

import java.util.List;

public record WordItem(
        String lang,          // "en" | "ja"
        String term,          // 단어
        String reading,       // ja: かな (en은 null)
        String phonetic,      // en: /fəˈnɛtɪk/ (ja는 null)
        List<String> meanings,
        String sourceUrl
) {}


