package com.example.demo.domain.order.toss;

import com.example.demo.domain.order.dto.OrderConfirmReq;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

@Component
public class TossPaymentsClient {

    private final WebClient webClient;

    @Value("${toss.secret-key}")
    private String secretKey;

    public TossPaymentsClient(WebClient.Builder builder) {
        this.webClient = builder
                .baseUrl("https://api.tosspayments.com")
                .build();
    }

    public TossConfirmRes confirm(OrderConfirmReq req) {
        String basic = Base64.getEncoder().encodeToString((secretKey + ":").getBytes(StandardCharsets.UTF_8));

        return webClient.post()
                .uri("/v1/payments/confirm")
                .header(HttpHeaders.AUTHORIZATION, "Basic " + basic)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of(
                        "paymentKey", req.paymentKey(),
                        "orderId", req.orderId(),
                        "amount", req.amount()
                ))
                .retrieve()
                .bodyToMono(TossConfirmRes.class)
                .block();
    }

    public record TossConfirmRes(
            String paymentKey,
            String orderId,
            String status,
            Long totalAmount
    ) {}
}
