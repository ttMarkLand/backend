package com.example.demo.base.attachment.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UploadStagingCleanupScheduler {

    private final UploadStagingCleanupService cleanupService;

    @Value("${app.upload.staging.cleanup.enabled:true}")
    private boolean enabled;

    @Scheduled(fixedDelayString = "${app.upload.staging.cleanup.fixedDelayMs:600000}")
    public void run() {
        if (!enabled) return;
        cleanupService.cleanupExpiredBatch();
    }
}
