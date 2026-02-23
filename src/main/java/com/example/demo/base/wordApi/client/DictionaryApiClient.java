package com.example.demo.base.wordApi.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class DictionaryApiClient {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public DictionaryApiClient(RestClient restClient, ObjectMapper objectMapper) {
        this.restClient = restClient;
        this.objectMapper = objectMapper;
    }

    public JsonNode lookupEn(String word) {
        String raw = restClient.get()
                .uri("https://api.dictionaryapi.dev/api/v2/entries/en/{word}", word)
                .retrieve()
                .body(String.class);

        try {
            return objectMapper.readTree(raw);
        } catch (Exception e) {
            throw new IllegalStateException("dictionary parse failed: " + word, e);
        }
    }
}
