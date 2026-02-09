package com.example.demo.domain.user.service;

import com.example.demo.domain.user.entity.UserSanctions;
import com.example.demo.domain.user.repository.UserSanctionsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserSanctionExpiryService {

    private final UserSanctionsRepository userSanctionsRepository;

    @Value("${app.user.sanctions.expiry.enabled:true}")
    private boolean enabled;

    @Value("${app.user.sanctions.expiry.batchSize:200}")
    private int batchSize;

    /**
     * 만료 대상( releasedAt=null && expiredAt<=now )을 배치로 찾아
     * releasedAt을 now로 채워 "자동 해제" 처리한다.
     *
     * - S3 같은 외부 리소스가 없으므로, 실패 시 다음 스케줄에서 재시도 가능.
     * - admin_id는 기존 제재를 등록한 admin_id를 유지(변경하지 않음).
     */
    public int expireOnceBatch() {
        if (!enabled) return 0;

        LocalDateTime now = LocalDateTime.now();

        List<Long> ids = userSanctionsRepository.findExpiredIds(
                now,
                PageRequest.of(0, Math.max(1, batchSize))
        );

        if (ids.isEmpty()) return 0;

        int ok = 0;
        for (Long id : ids) {
            try {
                if (expireOne(id, now)) ok++;
            } catch (Exception e) {
                // 하나 실패해도 나머지는 진행 (UploadStagingCleanupService 스타일)
                log.warn("[UserSanctionExpiry] expireOne failed. id={}, err={}", id, e.toString());
            }
        }

        if (ok > 0) {
            log.info("[UserSanctionExpiry] expired sanctions updated. count={}, now={}", ok, now);
        }
        log.debug("[UserSanctionExpiry] batch result ok={}, totalIds={}, now={}", ok, ids.size(), now);
        return ok;
    }

    /**
     * 단건 만료 처리:
     * - 현재 상태를 재확인(경합/수동해제/연장 등 고려)
     * - 조건이 맞으면 releasedAt=now 세팅 후 저장
     */
    @Transactional
    protected boolean expireOne(Long id, LocalDateTime now) {
        UserSanctions s = userSanctionsRepository.findById(id).orElse(null);
        if (s == null) return false;

        // 이미 해제(수동/자동)된 경우 스킵
        if (s.getReleasedAt() != null) return false;

        // expiredAt이 없거나, 아직 미래면 스킵(레이스 컨디션 대비)
        if (s.getExpiredAt() == null || s.getExpiredAt().isAfter(now)) return false;

        // 자동 만료: releasedAt만 채움 (adminId 등은 원본 유지)
        s.setReleasedAt(now);
        userSanctionsRepository.save(s);
        return true;
    }
}
