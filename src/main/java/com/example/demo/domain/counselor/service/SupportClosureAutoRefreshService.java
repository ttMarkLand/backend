package com.example.demo.domain.counselor.service;

import com.example.demo.domain.counselor.entity.KrHoliday;
import com.example.demo.domain.counselor.entity.SupportClosure;
import com.example.demo.domain.counselor.entity.SupportClosureSource;
import com.example.demo.domain.counselor.repository.KrHolidayRepository;
import com.example.demo.domain.counselor.repository.SupportClosureRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SupportClosureAutoRefreshService {

    private final SupportClosureRepository closureRepository;
    private final KrHolidayRepository holidayRepository;

    @Transactional
    public RefreshResult refresh(LocalDate from, LocalDate to) {
        LocalDateTime fromStart = from.atStartOfDay();
        LocalDateTime toExclusive = to.plusDays(1).atStartOfDay();

        // 1) 공휴일 로드
        Map<LocalDate, String> holidayMap = holidayRepository.findByHolidayDateBetween(from, to)
                .stream()
                .collect(Collectors.toMap(
                        KrHoliday::getHolidayDate,
                        KrHoliday::getName,
                        (a, b) -> a));

        // 2) 기존 AUTO 로드 (범위 내)
        List<SupportClosure> existingAutos = closureRepository
                .findBySourceAndStartAtGreaterThanEqualAndStartAtLessThan(
                        SupportClosureSource.AUTO, fromStart, toExclusive
                );

        // key = startAt|endAt (AUTO는 source 고정)
        Map<String, SupportClosure> existingMap = new HashMap<>();
        for (SupportClosure sc : existingAutos) {
            existingMap.put(keyOf(sc.getStartAt(), sc.getEndAt()), sc);
        }

        // 3) 이번에 있어야 하는 AUTO 대상 계산
        Set<String> desiredKeys = new HashSet<>();
        List<SupportClosure> toInsert = new ArrayList<>();
        int updated = 0;

        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            DayOfWeek dow = d.getDayOfWeek();
            boolean weekend = (dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY);
            String holidayName = holidayMap.get(d);

            if (!weekend && holidayName == null) continue;

            String reason = (holidayName != null)
                    ? holidayName
                    : (dow == DayOfWeek.SATURDAY ? "토요일" : "일요일");
            reason = limit100(reason);

            LocalDateTime startAt = d.atStartOfDay();
            LocalDateTime endAt = d.plusDays(1).atStartOfDay();

            String key = keyOf(startAt, endAt);
            desiredKeys.add(key);

            SupportClosure existing = existingMap.get(key);
            if (existing != null) {
                // ID 유지: row 재생성 금지, 필요 시 reason만 업데이트
                if (!Objects.equals(existing.getReason(), reason)) {
                    existing.setReason(reason);
                    updated++;
                }
                continue;
            }
            // 신규만 INSERT
            toInsert.add(SupportClosure.createAuto(startAt, endAt, reason));
        }

        // 4) 범위 내 기존 AUTO 중 이번 대상에서 빠진 건 삭제 (ID 유지 이슈와 무관, "동기화"를 위해 수행)
        List<Long> toDeleteIds = existingAutos.stream()
                .filter(sc -> !desiredKeys.contains(keyOf(sc.getStartAt(), sc.getEndAt())))
                .map(SupportClosure::getId)
                .toList();

        int deleted = 0;
        if (!toDeleteIds.isEmpty()) {
            closureRepository.deleteAllByIdInBatch(toDeleteIds);
            deleted = toDeleteIds.size();
        }

        // 5) 신규만 저장 (동일 범위 반복 refresh 시 toInsert는 0이 되어 ID 증가 없음)
        int inserted = 0;
        if (!toInsert.isEmpty()) {
            closureRepository.saveAll(toInsert);
            inserted = toInsert.size();
        }

        return new RefreshResult(from, to, deleted, inserted, updated);
    }

    private String keyOf(LocalDateTime startAt, LocalDateTime endAt) {
        return startAt.toString() + "|" + endAt.toString();
    }

    private String limit100(String s) {
        if (s == null) return "";
        return s.length() <= 100 ? s : s.substring(0, 100);
    }

    public record RefreshResult(
            LocalDate from,
            LocalDate to,
            int autoDeleted,
            int autoInserted,
            int autoUpdated
    ) {}
}