//package com.example.demo.domain.order.toss;
//
//import com.example.demo.domain.order.dto.OrderConfirmReq;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.MediaType;
//import org.springframework.stereotype.Component;
//import org.springframework.web.reactive.function.client.WebClient;
//
//import java.nio.charset.StandardCharsets;
//import java.util.Base64;
//import java.util.Map;
//import java.util.UUID;
//
//@Component
//public class TossPaymentsClient {
//
//    private final WebClient webClient;
//
//    @Value("${toss.secret-key}")
//    private String secretKey;
//
//    public TossPaymentsClient(WebClient.Builder builder) {
//        this.webClient = builder
//                .baseUrl("https://api.tosspayments.com")
//                .build();
//    }
//
//    private String basicAuth() {
//        // 시크릿 키 뒤에 ":" 붙여서 base64 인코딩 (공식 방식)
//        // ex) test_gsk_xxx:
//        String raw = secretKey + ":";
//        return Base64.getEncoder().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
//    }
//
//    public TossConfirmRes confirm(OrderConfirmReq req) {
//        String basic = basicAuth();
//
//        return webClient.post()
//                .uri("/v1/payments/confirm")
//                .header(HttpHeaders.AUTHORIZATION, "Basic " + basic)
//                .contentType(MediaType.APPLICATION_JSON)
//                .accept(MediaType.APPLICATION_JSON)
//                .bodyValue(Map.of(
//                        "paymentKey", req.paymentKey(),
//                        "orderId", req.orderId(),
//                        "amount", req.amount()
//                ))
//                .retrieve()
//                .bodyToMono(TossConfirmRes.class)
//                .block();
//    }
//
//    /**
//     * 결제 취소(전액/부분)
//     * - POST /v1/payments/{paymentKey}/cancel
//     * - cancelReason 필수, cancelAmount 있으면 부분취소(없으면 전액) :contentReference[oaicite:5]{index=5}
//     * - Idempotency-Key 헤더 권장(중복 취소 방어) :contentReference[oaicite:6]{index=6}
//     */
//    public TossCancelRes cancel(String paymentKey, String cancelReason) {
//        return cancel(paymentKey, cancelReason, null);
//    }
//
//    public TossCancelRes cancel(String paymentKey, String cancelReason, Long cancelAmount) {
//        String basic = basicAuth();
//
//        // POST 멱등성 보장용 (권장)
//        String idemKey = UUID.randomUUID().toString();
//
//        Map<String, Object> body = (cancelAmount == null)
//                ? Map.of("cancelReason", cancelReason)
//                : Map.of("cancelReason", cancelReason, "cancelAmount", cancelAmount);
//
//        return webClient.post()
//                .uri("/v1/payments/{paymentKey}/cancel", paymentKey)
//                .header(HttpHeaders.AUTHORIZATION, "Basic " + basic)
//                .header("Idempotency-Key", idemKey)
//                .contentType(MediaType.APPLICATION_JSON)
//                .accept(MediaType.APPLICATION_JSON)
//                .bodyValue(body)
//                .retrieve()
//                .bodyToMono(TossCancelRes.class)
//                .block();
//    }
//
//    public record TossConfirmRes(
//            String paymentKey,
//            String orderId,
//            String status,
//            Long totalAmount
//    ) {}
//
//    // 취소 응답은 Payment 객체(필드가 많음)로 내려오는데,
//    // 지금은 보상취소 여부/상태 확인용으로 최소 필드만 받음.
//    public record TossCancelRes(
//            String paymentKey,
//            String orderId,
//            String status,
//            Long totalAmount
//    ) {}
//}
