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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SupportClosureAutoRefreshService {

    private final SupportClosureRepository closureRepository;
    private final KrHolidayRepository holidayRepository;

    @Transactional
    public void refresh(LocalDate from, LocalDate to) {
        LocalDateTime fromStart = from.atStartOfDay();
        LocalDateTime toExclusive = to.plusDays(1).atStartOfDay();

        // 1) 공휴일 로드
        Map<LocalDate, String> holidayMap = holidayRepository.findByHolidayDateBetween(from, to)
                .stream()
                .collect(Collectors.toMap(KrHoliday::getHolidayDate, KrHoliday::getName, (a, b) -> a));

        // 2) AUTO만 삭제
        closureRepository.deleteBySourceAndStartAtRange(SupportClosureSource.AUTO, fromStart, toExclusive);

        // 3) 주말/공휴일 AUTO 재생성
        List<SupportClosure> toInsert = new ArrayList<>();

        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            DayOfWeek dow = d.getDayOfWeek();
            boolean weekend = (dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY);
            String holidayName = holidayMap.get(d);

            if (!weekend && holidayName == null) continue;

            String reason = (holidayName != null)
                    ? holidayName
                    : (dow == DayOfWeek.SATURDAY ? "토요일" : "일요일");

            String limitedReason = reason.length() <= 100 ? reason : reason.substring(0, 100);

            SupportClosure sc = SupportClosure.createAuto(
                    d.atStartOfDay(),
                    d.plusDays(1).atStartOfDay(),
                    limitedReason
            );

            toInsert.add(sc);

        }

        closureRepository.saveAll(toInsert);
    }
}