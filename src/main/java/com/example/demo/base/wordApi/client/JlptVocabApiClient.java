package com.example.demo.base.wordApi.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
@RequiredArgsConstructor
public class JlptVocabApiClient {

    private final RestClient restClient;

    public JlptWord randomWord(Integer level) {
        try {
            // level 파라미터는 선택 (API가 제공) :contentReference[oaicite:1]{index=1}
            if (level == null) {
                return restClient.get()
                        .uri("https://jlpt-vocab-api.vercel.app/api/words/random")
                        .header("User-Agent", "langlearn/1.0")
                        .retrieve()
                        .body(JlptWord.class);
            }

            return restClient.get()
                    .uri("https://jlpt-vocab-api.vercel.app/api/words/random?level={level}", level)
                    .header("User-Agent", "langlearn/1.0")
                    .retrieve()
                    .body(JlptWord.class);

        } catch (Exception e) {
            log.warn("jlpt-vocab-api random failed (level={})", level, e);
            return null;
        }
    }

    public record JlptWord(
            String word,
            String meaning,
            String furigana,
            String romaji,
            Integer level
    ) {}
}
