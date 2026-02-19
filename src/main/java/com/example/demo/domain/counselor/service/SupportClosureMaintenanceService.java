package com.example.demo.domain.counselor.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;

@Service
@RequiredArgsConstructor
public class SupportClosureMaintenanceService {

    private final KrHolidaySyncService holidaySyncService;
    private final SupportClosureAutoRefreshService autoRefreshService;

    @Transactional
    public MaintenanceRes refreshRolling(int rollingDays) {
        LocalDate from = LocalDate.now(ZoneId.of("Asia/Seoul"));
        LocalDate to = from.plusDays(rollingDays);

        var holiday = holidaySyncService.sync(from, to);
        var closure = autoRefreshService.refresh(from, to);

        return new MaintenanceRes(holiday, closure);
    }

    public record MaintenanceRes(KrHolidaySyncService.SyncResult holiday,
                                 SupportClosureAutoRefreshService.RefreshResult closure) {}
}
