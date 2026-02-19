package com.example.demo.domain.counselor.controller;

import com.example.demo.domain.counselor.Dto.SupportClosureDto;
import com.example.demo.domain.counselor.repository.SupportClosureRepository;
import com.example.demo.domain.counselor.service.SupportClosureQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/support/closure")
public class SupportClosureController {

    private final SupportClosureRepository closureRepository;
    private final SupportClosureQueryService queryService;

    // 휴무 데이터 테이블을 그대로 보여주는 조회
    // (from~to) 동안 등록된 휴무(support_closure) 행들을 리스트로 반환
    @GetMapping("/list")
    public List<SupportClosureDto.ClosureRow> list(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        LocalDateTime fromStart = from.atStartOfDay();
        LocalDateTime toExclusive = to.plusDays(1).atStartOfDay();

        return closureRepository
                .findByStartAtGreaterThanEqualAndStartAtLessThanOrderByStartAtAsc(fromStart, toExclusive)
                .stream()
                .map(SupportClosureDto.ClosureRow::from)
                .toList();
    }

    // 어떤 시각 at이 들어오면, 그 순간 상담 운영 가능한지(휴무인지) 를 true/false로 판정해서 반환
    // 단순 조회가 아니라 비즈니스 판정 API
    @GetMapping("/is-closed")
    public SupportClosureQueryService.IsClosedRes isClosed(@RequestParam String at) {
        return queryService.isClosed(parseDateTimeLocal(at));
    }

    private LocalDateTime parseDateTimeLocal(String s) {
        DateTimeFormatter f1 = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
        DateTimeFormatter f2 = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        try { return LocalDateTime.parse(s, f1); }
        catch (Exception ignore) { return LocalDateTime.parse(s, f2); }
    }
}
