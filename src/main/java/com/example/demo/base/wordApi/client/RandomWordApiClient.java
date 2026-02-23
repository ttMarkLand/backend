package com.example.demo.base.wordApi.client;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class RandomWordApiClient {

    private final RestClient restClient;

    public RandomWordApiClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public List<String> randomEnglishWords(int number) {
        return restClient.get()
                .uri("https://random-word-api.herokuapp.com/word?number={n}", number)
                .retrieve()
                .body(new ParameterizedTypeReference<List<String>>() {});
    }
}
