package com.example.demo.base.wordApi.service;

import com.example.demo.base.wordApi.client.DictionaryApiClient;
import com.example.demo.base.wordApi.client.JlptVocabApiClient;
import com.example.demo.base.wordApi.client.RandomWordApiClient;
import com.example.demo.base.wordApi.dto.WordItem;
import com.example.demo.base.wordApi.dto.WordPackRes;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class HomeWordService {

    private final RandomWordApiClient randomWordApiClient;
    private final DictionaryApiClient dictionaryApiClient;

    // ✅ Jisho 대신 이걸 씀
    private final JlptVocabApiClient jlptVocabApiClient;

    public WordPackRes getWordPack(int perLang) {
        int n = Math.max(1, Math.min(perLang, 5));

        List<WordItem> en = safeEnglish(n);
        List<WordItem> ja = safeJapanese(n, null); // 필요하면 level 넣어도 됨 (예: 5)

        return new WordPackRes(
                Map.of("en", en, "ja", ja),
                Instant.now()
        );
    }

    private List<WordItem> safeEnglish(int n) {
        try {
            List<String> words = randomWordApiClient.randomEnglishWords(n);
            List<WordItem> items = new ArrayList<>();

            for (String w : words) {
                try {
                    JsonNode root = dictionaryApiClient.lookupEn(w);
                    JsonNode entry0 = root != null && root.isArray() && root.size() > 0 ? root.get(0) : null;

                    String phonetic = null;
                    List<String> meanings = List.of();

                    if (entry0 != null) {
                        phonetic = pickPhonetic(entry0);
                        meanings = pickMeanings(entry0, 3);
                    }

                    items.add(new WordItem("en", w, null, phonetic, meanings, "https://dictionaryapi.dev/"));
                } catch (Exception inner) {
                    log.debug("dictionary lookup failed: {}", w, inner);
                    items.add(new WordItem("en", w, null, null, List.of(), "https://dictionaryapi.dev/"));
                }
            }
            return items;
        } catch (Exception e) {
            log.warn("random english words failed", e);
            return List.of();
        }
    }

    private List<WordItem> safeJapanese(int n, Integer level) {
        try {
            List<WordItem> out = new ArrayList<>();
            Set<String> seen = new HashSet<>();

            int maxAttempts = 30; // 중복/실패 대비
            for (int attempt = 0; attempt < maxAttempts && out.size() < n; attempt++) {
                var w = jlptVocabApiClient.randomWord(level);
                if (w == null) continue;

                String term = w.word();
                if (term == null || term.isBlank()) continue;
                if (!seen.add(term)) continue;

                List<String> meanings = splitMeanings(w.meaning());

                // sourceUrl은 Jisho 검색 링크로 걸어두면 UX 좋음
                String sourceUrl = "https://jisho.org/search/" + urlEncode(term);

                out.add(new WordItem(
                        "ja",
                        term,
                        blankToNull(w.furigana()),
                        null,
                        meanings,
                        sourceUrl
                ));
            }

            if (out.isEmpty()) log.warn("ja words empty from jlpt-vocab-api (level={})", level);
            return out;
        } catch (Exception e) {
            log.warn("ja words build failed", e);
            return List.of();
        }
    }

    private List<String> splitMeanings(String meaning) {
        if (meaning == null || meaning.isBlank()) return List.of();
        // 예: "sail; voyage" :contentReference[oaicite:3]{index=3}
        String[] parts = meaning.split("[;/,]");
        List<String> out = new ArrayList<>();
        for (String p : parts) {
            String s = p.trim();
            if (!s.isBlank()) out.add(s);
            if (out.size() >= 3) break;
        }
        return out;
    }

    private String urlEncode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    private String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }

    private String pickPhonetic(JsonNode entry0) {
        JsonNode p = entry0.get("phonetic");
        if (p != null && p.isTextual() && !p.asText().isBlank()) return p.asText();

        JsonNode phonetics = entry0.get("phonetics");
        if (phonetics != null && phonetics.isArray()) {
            for (JsonNode ph : phonetics) {
                JsonNode text = ph.get("text");
                if (text != null && text.isTextual() && !text.asText().isBlank()) return text.asText();
            }
        }
        return null;
    }

    private List<String> pickMeanings(JsonNode entry0, int limit) {
        List<String> out = new ArrayList<>();
        JsonNode meanings = entry0.get("meanings");
        if (meanings == null || !meanings.isArray()) return out;

        for (JsonNode m : meanings) {
            JsonNode defs = m.get("definitions");
            if (defs == null || !defs.isArray()) continue;

            for (JsonNode d : defs) {
                JsonNode def = d.get("definition");
                if (def != null && def.isTextual() && !def.asText().isBlank()) {
                    out.add(def.asText());
                    if (out.size() >= limit) return out;
                }
            }
        }
        return out;
    }
}
