package com.example.demo.base.wordApi.dto;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record WordPackRes(
        Map<String, List<WordItem>> items, // {"en":[..2], "ja":[..2]}
        Instant generatedAt
) {}
