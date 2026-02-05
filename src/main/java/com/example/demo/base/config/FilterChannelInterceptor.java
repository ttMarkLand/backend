//package com.example.demo.base.config;
//
//import com.example.demo.domain.auth.service.AuthService;
//import io.jsonwebtoken.Claims;
//import lombok.RequiredArgsConstructor;
//import org.springframework.messaging.Message;
//import org.springframework.messaging.MessageChannel;
//import org.springframework.messaging.MessageDeliveryException;
//import org.springframework.messaging.simp.stomp.StompCommand;
//import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
//import org.springframework.messaging.support.ChannelInterceptor;
//import org.springframework.messaging.support.MessageHeaderAccessor;
//import org.springframework.stereotype.Component;
//
//@Component
//@RequiredArgsConstructor
//public class FilterChannelInterceptor implements ChannelInterceptor {
//
//    private final AuthService authService;
//
//    @Override
//    public Message<?> preSend(Message<?> message, MessageChannel channel) {
//        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
//
//        // 1. CONNECT 단계에서만 인증 수행 (리소스 절약)
//        if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
//            String authToken = accessor.getFirstNativeHeader("Authorization");
//
//            if (authToken == null || authToken.isBlank()) {
//                throw new MessageDeliveryException("인증 헤더가 비어있습니다.");
//            }
//
//            try {
//                // 2. 검증과 데이터 추출 (단일 파싱)
//                Claims claims = authService.parseAndValidateToken(authToken);
//
//                // 3. Subject(sub)에 저장된 userId 추출 및 변환
//                Long userId = Long.valueOf(claims.getSubject());
//
//                // 4. 세션 유저 설정 (StompPrincipal 활용)
//                accessor.setUser(new StompPrincipal(userId));
//
//            } catch (Exception e) {
//                // 토큰 변조, 만료 등 모든 검증 실패 시 연결 차단
//                throw new MessageDeliveryException("인증 실패: " + e.getMessage());
//            }
//        }
//        return message;
//    }
//}
