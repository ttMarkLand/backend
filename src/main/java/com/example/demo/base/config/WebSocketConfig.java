package com.example.demo.base.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker // STOMP 메시지 핸들링 활성화
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final FilterChannelInterceptor filterChannelInterceptor;

    @Value("#{'${app.ws.allowed-origin-patterns}'.split(',')}")
    private String[] allowedOriginPatterns;

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry){
        registry.addEndpoint("/ws-chat")  // 웹소켓 연결 포인트(Handshake) 주소
                .setAllowedOriginPatterns(allowedOriginPatterns)
//                .setAllowedOriginPatterns("http://localhost:3000") // CORS 설정, 특정도메인 허용
                .setAllowedOrigins(allowedOriginPatterns) // Sock JS 사용 시 필요할 수 있음
                .withSockJS(); // 구형 브라우저 대응용 Sock JS 활성화
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry){
        // 클라이언트가 메시지를 보낼 때 붙이는 접두사 (Controller의 @MessageMapping으로 라우팅)
        // 메시지 보낼 때: /app/메시지경로
        registry.setApplicationDestinationPrefixes("/app");

        // 메시지 구독할 때: /topic/채팅방번호
        registry.enableSimpleBroker("/topic", "/queue");
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        // 이 부분이 있어야 아까 만든 JWT 검증 로직이 동작함.
        registration.interceptors(filterChannelInterceptor);
    }

}


