package com.example.demo.base.config;

import com.example.demo.domain.auth.service.AuthService;
import com.example.demo.domain.counselor.service.CounselorAbsenceService;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
@Slf4j
@Component
@RequiredArgsConstructor
public class FilterChannelInterceptor implements ChannelInterceptor {

    private final AuthService authService;
    private final CounselorAbsenceService counselorAbsenceService;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        // 1. CONNECT 단계에서만 인증 수행 (리소스 절약)
        if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
            String authToken = accessor.getFirstNativeHeader("Authorization");

            if (authToken == null || authToken.isBlank()) {
                throw new MessageDeliveryException("인증 헤더가 비어있습니다.");
            }

            // 프론트엔드 코드(ChatStompProvider)에서 붙여서 보낸 Bearer 접두사 제거 로직
            if (authToken.startsWith("Bearer ")) {
                authToken = authToken.substring(7); // "Bearer " 7글자 제거
            }

            try {
                // 2. 검증과 데이터 추출 (단일 파싱)
                Claims claims = authService.parseAndValidateToken(authToken);

                // 3. Subject(sub)에 저장된 userId 추출 및 변환
                Long userId = Long.valueOf(claims.getSubject());
                String role = (String) claims.get("role");

                // 4. 상담사 권한일 경우 휴무일/주말 정책 적용
                if("counselor".equals(role)){
                    if (!counselorAbsenceService.isServiceDay(LocalDate.now())){
                        throw new MessageDeliveryException("상담 운영 시간이 아닙니다.");
                    }
                }

                // 5. 세션 유저 설정 (StompPrincipal 활용)
                accessor.setUser(new StompPrincipal(userId));

                // [디버깅용 로그] 연결 성공 시 로그가 찍히는지
                log.info("STOMP 연결 성공: UserID={}", userId);

            } catch (MessageDeliveryException e){
                // 비지니스 로직 예외(휴무일) 그대로 던지기
                throw e;
            } catch (Exception e) {
                // 토큰 변조, 만료 등 모든 검증 실패 시 예외 처리
                throw new MessageDeliveryException("인증 실패: " + e.getMessage());
            }
        }
        return message;
    }
}
