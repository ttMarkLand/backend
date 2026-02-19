package com.example.demo.domain.counselor.service;

import com.example.demo.domain.counselor.entity.KrHoliday;
import com.example.demo.domain.counselor.repository.KrHolidayRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

@Service
@RequiredArgsConstructor
public class KrHolidaySyncService {
    private final KasiHolidayApiClient apiClient;
    private final KrHolidayRepository repo;

    @Transactional
    public SyncResult sync(LocalDate from, LocalDate to) {
        // 1) 월 목록 생성
        YearMonth start = YearMonth.from(from);
        YearMonth end = YearMonth.from(to);

        List<YearMonth> months = new ArrayList<>();
        for (YearMonth cur = start; !cur.isAfter(end); cur = cur.plusMonths(1)) {
            months.add(cur);
        }

        // 2) API로 모아서 Map(LocalDate -> name set)
        Map<LocalDate, LinkedHashSet<String>> map = new HashMap<>();
        for (YearMonth ym : months) {
            for (var it : apiClient.fetchMonth(ym)) {
                if (!it.holiday()) continue;
                if (it.date().isBefore(from) || it.date().isAfter(to)) continue;
                map.computeIfAbsent(it.date(), d -> new LinkedHashSet<>()).add(it.name());
            }
        }

        // 3) 범위 데이터 삭제 후 재삽입 (추가/취소/명칭변경까지 정합성 확보)
        repo.deleteByHolidayDateBetween(from, to);

        List<KrHoliday> list = map.entrySet().stream().map(e -> {
            KrHoliday h = new KrHoliday();
            h.setHolidayDate(e.getKey());
            h.setName(String.join(" / ", e.getValue()));
            return h;
        }).toList();

        repo.saveAll(list);
        return new SyncResult(from, to, months.size(), list.size());
    }

    public record SyncResult(LocalDate from, LocalDate to, int monthsFetched, int holidaysInserted) {}
}