package com.example.demo.base.config;

import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.auth.service.AuthService;
import com.example.demo.domain.chat.repository.ChatSessionAccessView;
import com.example.demo.domain.chat.repository.ChatSessionRepository;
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

import java.time.ZoneId;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class FilterChannelInterceptor implements ChannelInterceptor {

    private final AuthService authService;
    private final ChatSessionRepository chatSessionRepository;

    private static final ZoneId KST = ZoneId.of("Asia/Seoul");

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null) return message;

        StompCommand cmd = accessor.getCommand();
        if (cmd == null) return message;

        // =========================================================
        // 1) CONNECT: 인증 + Principal 세팅
        // =========================================================
        if (StompCommand.CONNECT.equals(cmd)) {
            String authToken = accessor.getFirstNativeHeader("Authorization");
            if (authToken == null || authToken.isBlank()) {
                throw new MessageDeliveryException("인증 헤더가 비어있습니다.");
            }

            String token = authToken.replaceFirst("(?i)^Bearer\\s+", "").trim();
            token = token.replace("\"", "").trim();

            if (token.isBlank()) {
                throw new MessageDeliveryException("인증 실패: 토큰 비어있음");
            }

            if (token.split("\\.").length != 3) {
                throw new MessageDeliveryException("인증 실패: JWT 형식 오류");
            }

            try {
                Claims claims = authService.parseAndValidateToken(token);

                Long userId = Long.valueOf(claims.getSubject());
                Object rolesClaim = claims.get("roles");
                java.util.List<String> roles;

                if (rolesClaim instanceof java.util.Collection<?> c) {
                    roles = c.stream().map(String::valueOf).toList();
                } else if (rolesClaim instanceof String s && !s.isBlank()) {
                    roles = java.util.List.of(s);
                } else {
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

                boolean isCounselorRole = roles.stream()
                        .filter(Objects::nonNull)
                        .map(String::trim)
                        .anyMatch(r ->
                                "ROLE_COUNSELOR".equalsIgnoreCase(r)
                                        || "COUNSELOR".equalsIgnoreCase(r)
                                        || "counselor".equalsIgnoreCase(r)
                                        || "ROLE_ADMIN_COUNSEL".equalsIgnoreCase(r)
                                        || "ROLE_ADMIN_COUNSELOR".equalsIgnoreCase(r)
                                        || "ROLE_COUNSEL".equalsIgnoreCase(r)
                                        || "ADMIN_COUNSEL".equalsIgnoreCase(r)
                                        || "ADMIN_COUNSELOR".equalsIgnoreCase(r)
                        );

                String role = isCounselorRole ? "counselor" : "student";
                log.info("[WS] userId={}, roles={}, normalizedRole={}", userId, roles, role);

                CustomUserDetails userDetails = authService.loadCustomUserDetails(userId, role);

                Authentication authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails, null, userDetails.getAuthorities()
                        );

                accessor.setUser(authentication);
                log.info("STOMP 연결 성공: UserID={}", userId);
                return message;

            } catch (MessageDeliveryException e) {
                throw e;
            } catch (Exception e) {
                throw new MessageDeliveryException("인증 실패: " + e.getMessage());
            }
        }

        // =========================================================
        // 2) SUBSCRIBE / SEND 인가
        // =========================================================
        if (StompCommand.SUBSCRIBE.equals(cmd) || StompCommand.SEND.equals(cmd)) {

            String dest = accessor.getDestination();
            if (dest == null || dest.isBlank()) {
                throw new MessageDeliveryException("destination이 비어있습니다.");
            }

            if (!(accessor.getUser() instanceof Authentication auth)) {
                throw new MessageDeliveryException("인증 정보가 없습니다.");
            }
            if (!(auth.getPrincipal() instanceof CustomUserDetails cud)) {
                throw new MessageDeliveryException("인증 Principal 타입이 올바르지 않습니다.");
            }

            Long myUserId = cud.getId();

            boolean isCounselor = auth.getAuthorities().stream()
                    .map(a -> a.getAuthority())
                    .filter(Objects::nonNull)
                    .map(String::trim)
                    .anyMatch(r ->
                            "ROLE_COUNSELOR".equalsIgnoreCase(r)
                                    || "ROLE_ADMIN_COUNSEL".equalsIgnoreCase(r)
                                    || "ROLE_ADMIN_COUNSELOR".equalsIgnoreCase(r)
                                    || "ROLE_COUNSEL".equalsIgnoreCase(r)
                    );

            // -------------------------
            // SUBSCRIBE
            // -------------------------
            if (StompCommand.SUBSCRIBE.equals(cmd)) {

                // user queue는 양쪽 모두 허용 (errors/reply)
                if (dest.startsWith("/user/queue/")) {
                    return message;
                }

                // 상담사 알림(inquiries)
                if ("/topic/admin/inquiries".equals(dest)) {
                    if (!isCounselor) throw new MessageDeliveryException("상담사만 구독할 수 있습니다.");
                    return message;
                }

                // ✅ room topic: /topic/chat/{roomId}
                if (dest.startsWith("/topic/chat/")) {
                    Long roomId = parseRoomId(dest, "/topic/chat/");

                    ChatSessionAccessView session = requireSession(roomId);

                    // ✅ 학생: 내 방 + startedAt != null(수락 후) 이어야 구독 허용
                    if (!isCounselor) {
                        if (!Objects.equals(session.getUserId(), myUserId)) {
                            throw new MessageDeliveryException("다른 사용자의 채팅방을 구독할 수 없습니다.");
                        }
                        if (session.getStartedAt() == null || session.getEndedAt() != null) {
                            throw new MessageDeliveryException("아직 상담이 시작되지 않았거나 종료된 방입니다.");
                        }
                        return message;
                    }

                    // ✅ 상담사: counselorId 일치 + startedAt != null(수락 후) 이어야 구독 허용
                    if (!Objects.equals(session.getCounselorId(), myUserId)) {
                        throw new MessageDeliveryException("배정되지 않은 방을 구독할 수 없습니다.");
                    }
                    if (session.getStartedAt() == null || session.getEndedAt() != null) {
                        throw new MessageDeliveryException("아직 상담이 시작되지 않았거나 종료된 방입니다.");
                    }

                    return message;
                }

                throw new MessageDeliveryException("허용되지 않은 SUBSCRIBE 목적지입니다: " + dest);
            }

            // -------------------------
            // SEND
            // -------------------------
            if (StompCommand.SEND.equals(cmd)) {

                // ✅ 공통 SEND: /app/chat/send/{roomId}
                if (dest.startsWith("/app/chat/send/")) {
                    Long roomId = parseRoomId(dest, "/app/chat/send/");

                    ChatSessionAccessView session = requireSession(roomId);

                    // startedAt != null(수락 후) + endedAt == null만 전송 가능
                    if (session.getStartedAt() == null || session.getEndedAt() != null) {
                        throw new MessageDeliveryException("상담이 시작되지 않았거나 종료된 방입니다.");
                    }

                    if (isCounselor) {
                        if (!Objects.equals(session.getCounselorId(), myUserId)) {
                            throw new MessageDeliveryException("배정되지 않은 방에는 메시지를 보낼 수 없습니다.");
                        }
                        return message;
                    } else {
                        if (!Objects.equals(session.getUserId(), myUserId)) {
                            throw new MessageDeliveryException("내 방이 아닌 곳에는 메시지를 보낼 수 없습니다.");
                        }
                        return message;
                    }
                }

                // (호환) 예전 목적지가 남아있다면 필요시 허용/차단 유지 가능
                throw new MessageDeliveryException("허용되지 않은 SEND 목적지입니다: " + dest);
            }
        }

        return message;
    }

    private Long parseRoomId(String dest, String prefix) {
        String raw = dest.substring(prefix.length()).trim();
        try {
            return Long.valueOf(raw);
        } catch (Exception e) {
            throw new MessageDeliveryException("roomId 형식이 올바르지 않습니다: " + dest);
        }
    }

    private ChatSessionAccessView requireSession(Long roomId) {
        Optional<ChatSessionAccessView> opt = chatSessionRepository.findAccessViewById(roomId);
        if (opt.isEmpty()) {
            throw new MessageDeliveryException("채팅방이 존재하지 않습니다. roomId=" + roomId);
        }
        return opt.get();
    }
}
