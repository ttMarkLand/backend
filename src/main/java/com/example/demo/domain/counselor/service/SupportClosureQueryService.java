package com.example.demo.domain.counselor.service;

import com.example.demo.domain.counselor.repository.KrHolidayRepository;
import com.example.demo.domain.counselor.repository.SupportClosureRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.*;

@Service
@RequiredArgsConstructor
public class SupportClosureQueryService {

    private final SupportClosureRepository closureRepository;
    private final KrHolidayRepository holidayRepository;

    public IsClosedRes isClosed(LocalDateTime at) {
        return closureRepository.findFirstOverlapping(at)
                .map(sc -> new IsClosedRes(true, sc.getReason(), sc.getSource().name()))
                .orElseGet(() -> ruleFallback(at));
    }

    private IsClosedRes ruleFallback(LocalDateTime at) {
        LocalDate d = at.toLocalDate();
        DayOfWeek dow = d.getDayOfWeek();

        if (dow == DayOfWeek.SATURDAY) return new IsClosedRes(true, "토요일", "RULE");
        if (dow == DayOfWeek.SUNDAY) return new IsClosedRes(true, "일요일", "RULE");

        if (holidayRepository.existsByHolidayDate(d)) {
            String name = holidayRepository.findById(d).map(h -> h.getName()).orElse("공휴일");
            return new IsClosedRes(true, name, "HOLIDAY");
        }

        return new IsClosedRes(false, null, null);
    }

    public record IsClosedRes(boolean closed, String reason, String source) {}
}
