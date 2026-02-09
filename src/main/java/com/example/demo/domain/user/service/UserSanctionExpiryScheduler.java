package com.example.demo.domain.user.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserSanctionExpiryScheduler {

    private final UserSanctionExpiryService userSanctionExpiryService;

    @Value("${app.user.sanctions.expiry.enabled:true}")
    private boolean enabled;

    /**
     * 기본: 10분마다(600000ms) 실행
     * - fixedDelay: "이전 실행이 끝난 뒤"부터 카운트 시작 (중복 실행 방지에 유리)
     */
    @Scheduled(fixedDelayString = "${app.user.sanctions.expiry.fixedDelayMs:600000}")
    public void run() {
        log.debug("[UserSanctionExpiryScheduler] tick (enabled={})", enabled);
        if (!enabled) return;

        try {
            int expired = userSanctionExpiryService.expireOnceBatch();
            if (expired > 0) {
                log.info("[UserSanctionExpiryScheduler] expired count={}", expired);
            }
        } catch (Exception e) {
            // 배치 전체가 죽지 않게 보호
            log.error("[UserSanctionExpiryScheduler] run failed: {}", e.toString(), e);
        }
    }
}
