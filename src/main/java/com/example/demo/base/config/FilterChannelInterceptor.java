package com.example.demo.base.config;

import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.auth.JWT.JWTTokenProvider;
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
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;

@Slf4j
@Component
@RequiredArgsConstructor
public class FilterChannelInterceptor implements ChannelInterceptor {

    private final AuthService authService;
    private final CounselorAbsenceService counselorAbsenceService;
    private final JWTTokenProvider jwtProvider;

    private static final ZoneId KST = ZoneId.of("Asia/Seoul");

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if(accessor == null) return message;

        StompCommand cmd = accessor.getCommand();
        if (cmd == null) return message;

        // =========================================================
        // 1) CONNECT: 인증(토큰 검증) + Principal(세션) 세팅
        // =========================================================
        if (StompCommand.CONNECT.equals(cmd)) {
            String authToken = accessor.getFirstNativeHeader("Authorization");

            if (authToken == null || authToken.isBlank()) {
                throw new MessageDeliveryException("인증 헤더가 비어있습니다.");
            }

            // Bearer 제거(중복 Bearer, 대소문자, 공백 모두 방어)
            String token = authToken.replaceFirst("(?i)^Bearer\\s+", "").trim();

            // 혹시 따옴표로 감싸져 들어오는 케이스 방어
            token = token.replace("\"", "").trim();

            if (token.isBlank()) {
                throw new MessageDeliveryException("인증 실패: 토큰 비어있음");
            }

            // JWT 최소 형식 체크 (xxx.yyy.zzz)
            if (token.split("\\.").length != 3) {
                throw new MessageDeliveryException("인증 실패: JWT 형식 오류");
            }


            try {
                Claims claims = authService.parseAndValidateToken(token);

                // 디버깅 로그
                log.info("[WS] token len={}, head={}, tail={}",
                        authToken.length(),
                        authToken.substring(0, Math.min(12, authToken.length())),
                        authToken.substring(Math.max(0, authToken.length()-12))
                );

                Long userId = Long.valueOf(claims.getSubject());
                Object rolesClaim = claims.get("roles");
                java.util.List<String> roles;

                if (rolesClaim instanceof java.util.Collection<?> c) {
                    roles = c.stream().map(String::valueOf).toList();
                } else if (rolesClaim instanceof String s && !s.isBlank()) {
                    roles = java.util.List.of(s);
                } else {
                    // ✅ fallback: role 단일 키도 허용
                    Object roleClaim = claims.get("role");
                    if (roleClaim instanceof String rs && !rs.isBlank()) {
                        roles = java.util.List.of(rs);
                    } else {
                        roles = java.util.List.of();
                    }
                }

                if (roles.isEmpty()) {
                    log.warn("[WS] claims keys={}", claims.keySet());
                    throw new MessageDeliveryException("인증 실패: roles 클레임이 없습니다.");
                }

// =========================================================
// ✅ counselor 판별 (ROLE_COUNSELOR / COUNSELOR / counselor 모두 허용)
// 그리고 네 서비스가 기대하는 "counselor" / "student" 로 normalize
// =========================================================
                boolean isCounselorRole = roles.stream()
                        .filter(java.util.Objects::nonNull)
                        .map(String::trim)
                        .anyMatch(r ->
                                "ROLE_COUNSELOR".equalsIgnoreCase(r)
                                        || "COUNSELOR".equalsIgnoreCase(r)
                                        || "counselor".equalsIgnoreCase(r)

                                        // ✅ 상담사 계열 추가 (너 로그에 나온 ROLE_ADMIN_COUNSEL 포함)
                                        || "ROLE_ADMIN_COUNSEL".equalsIgnoreCase(r)
                                        || "ROLE_ADMIN_COUNSELOR".equalsIgnoreCase(r)
                                        || "ROLE_COUNSEL".equalsIgnoreCase(r)
                                        || "ADMIN_COUNSEL".equalsIgnoreCase(r)
                                        || "ADMIN_COUNSELOR".equalsIgnoreCase(r)
                        );

                String role = isCounselorRole ? "counselor" : "student";

// =========================================================
// (선택) 디버그 로그
// =========================================================
                log.info("[WS] userId={}, roles={}, normalizedRole={}", userId, roles, role);

// =========================================================
// ✅ 상담사 권한일 경우 휴무일/주말 정책 적용
// =========================================================
                if ("counselor".equals(role)) {
                    java.time.LocalDate todayKst = java.time.LocalDate.now(KST);
                    if (!counselorAbsenceService.isServiceDay(todayKst)) {
                        throw new MessageDeliveryException("상담 운영 시간이 아닙니다.");
                    }
                }

// =========================================================
// ✅ CustomUserDetails + Authentication(Principal) 심기
// =========================================================
                CustomUserDetails userDetails = authService.loadCustomUserDetails(userId, role);

                org.springframework.security.core.Authentication authentication =
                        new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                                userDetails, null, userDetails.getAuthorities()
                        );

                accessor.setUser(authentication);

                log.info("STOMP 연결 성공: UserID={}", userId);
                return message;

            } catch (MessageDeliveryException e){
                // 비지니스 로직 예외(휴무일) 그대로 던지기
                throw e;
            } catch (Exception e) {
                // 토큰 변조, 만료 등 모든 검증 실패 시 예외 처리
                throw new MessageDeliveryException("인증 실패: " + e.getMessage());
            }
        }


        // =========================================================
        // 2) CONNECT 이후: SUBSCRIBE / SEND 목적지 인가 검사
        // =========================================================

        /*
            학생:
                SUBSCRIBE 허용: /user/queue/errors, /user/queue/reply, /topic/chat/{myUserId}
                SEND 허용: /app/inquiry/send

            상담사:
                SUBSCRIBE 허용: /topic/admin/inquiries, /topic/chat/{anyStudentId}
                SEND 허용: /app/inquiry/reply/{studentId}

            ** Principal은 CONNECT 때 Authentication으로 심어서 CustomUserDetails가 들어있음.
            */

        if (StompCommand.SUBSCRIBE.equals(cmd) || StompCommand.SEND.equals(cmd)) {
            String dest = accessor.getDestination();
            if (dest == null || dest.isBlank()) {
                throw new MessageDeliveryException("destination이 비어있습니다.");
            }

            // CONNECT에서 setUser(authentication) 했으므로 Authentication이 들어있어야 함
            if (!(accessor.getUser() instanceof Authentication auth)) {
                throw new MessageDeliveryException("인증 정보가 없습니다.");
            }
            if (!(auth.getPrincipal() instanceof CustomUserDetails cud)) {
                throw new MessageDeliveryException("인증 Principal 타입이 올바르지 않습니다.");
            }

            Long myUserId = cud.getId();

            boolean isCounselor = auth.getAuthorities().stream()
                    .map(a -> a.getAuthority())
                    .filter(java.util.Objects::nonNull)
                    .map(String::trim)
                    .anyMatch(r ->
                            "ROLE_COUNSELOR".equalsIgnoreCase(r)
                                    || "ROLE_ADMIN_COUNSEL".equalsIgnoreCase(r)
                                    || "ROLE_ADMIN_COUNSELOR".equalsIgnoreCase(r)
                                    || "ROLE_COUNSEL".equalsIgnoreCase(r)
                    );


            // -------------------------
            // SUBSCRIBE 인가
            // -------------------------
            if (StompCommand.SUBSCRIBE.equals(cmd)) {

                // /user/queue/** 는 유저별 라우팅이므로 보통 허용(실제 전달은 현재 Principal 기반으로 매핑됨)
                if (dest.startsWith("/user/queue/")) {
                    return message;
                }

                // 학생: /topic/chat/{myUserId} 만
                // 상담사: /topic/chat/{anyStudentId} 허용(추후 배정 세션만으로 제한 가능)
                if (dest.startsWith("/topic/chat/")) {
                    String target = dest.substring("/topic/chat/".length());

                    if (!isCounselor && !String.valueOf(myUserId).equals(target)) {
                        throw new MessageDeliveryException("다른 사용자의 채팅방을 구독할 수 없습니다.");
                    }
                    return message;
                }

                // 상담사 알림
                if ("/topic/admin/inquiries".equals(dest)) {
                    if (!isCounselor) {
                        throw new MessageDeliveryException("상담사만 구독할 수 있습니다.");
                    }
                    return message;
                }

                throw new MessageDeliveryException("허용되지 않은 SUBSCRIBE 목적지입니다: " + dest);
            }

            // -------------------------
            // SEND 인가
            // -------------------------
            if (StompCommand.SEND.equals(cmd)) {

                // 학생만 상담요청 전송
                if ("/app/inquiry/send".equals(dest)) {
                    if (isCounselor) {
                        throw new MessageDeliveryException("상담사는 inquiry/send를 호출할 수 없습니다.");
                    }
                    return message;
                }

                // 상담사만 reply 전송
                if (dest.startsWith("/app/inquiry/reply/")) {
                    if (!isCounselor) {
                        throw new MessageDeliveryException("상담사만 reply를 전송할 수 있습니다.");
                    }
                    return message;
                }

                throw new MessageDeliveryException("허용되지 않은 SEND 목적지입니다: " + dest);
            }
        }

        // 나머지 프레임(UNSUBSCRIBE, DISCONNECT 등)은 기본 통과
        return message;
    }
}


