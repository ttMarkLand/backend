package com.example.demo.domain.counselor.job;

import com.example.demo.domain.counselor.config.SupportClosureProperties;
import com.example.demo.domain.counselor.service.SupportClosureMaintenanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SupportClosureMaintenanceJob {

    private final SupportClosureProperties props;
    private final SupportClosureMaintenanceService maintenanceService;

    @Scheduled(cron = "${support.closure.cron}", zone = "Asia/Seoul")
    public void runDaily() {
        log.info("[SupportClosureJob] start rollingDays={}", props.getRollingDays());
        var res = maintenanceService.refreshRolling(props.getRollingDays());
        log.info("[SupportClosureJob] done holiday={}, closure={}", res.holiday(), res.closure());
    }
}
