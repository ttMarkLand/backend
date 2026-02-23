package com.example.demo.domain.board.service;

import com.example.demo.domain.board.repository.PostAttRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PostAttachmentCleanupJob {

    private final PostAttRepository postAttRepository;
    private final PostAttachmentService postAttachmentService;

    @Scheduled(cron = "0 10 * * * *")
    @Transactional
    public void cleanupExpiredTempAttachments() {
        LocalDateTime cutoff = LocalDateTime.now().minusHours(6);

        List<Long> expiredIds = postAttRepository.findExpiredTempIds(cutoff);
        if (expiredIds.isEmpty()) return;

        for (Long id : expiredIds) {
            try {
                postAttachmentService.deleteStagingAndTempRow(id);
            } catch (Exception e) {
                log.warn("cleanup failed for temp attachmentId={}", id, e);
            }
        }

        log.info("cleanupExpiredTempAttachments: deleted {}", expiredIds.size());
    }
}