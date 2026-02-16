package com.example.demo.domain.counselor.controller;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.counselor.config.SupportClosureProperties;
import com.example.demo.domain.counselor.Dto.SupportClosureDto;
import com.example.demo.domain.counselor.entity.SupportClosure;
import com.example.demo.domain.counselor.entity.SupportClosureSource;
import com.example.demo.domain.counselor.repository.SupportClosureRepository;
import com.example.demo.domain.counselor.service.SupportClosureMaintenanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/master/support-closure")
public class AdminSupportClosureController {

    private final SupportClosureRepository closureRepository;
    private final SupportClosureProperties props;
    private final SupportClosureMaintenanceService maintenanceService;

    @GetMapping("/list")
    public List<SupportClosureDto.ClosureRow> list(
            @RequestParam LocalDate from,
            @RequestParam LocalDate to,
            @AuthenticationPrincipal CustomUserDetails user
    ) {

        LocalDateTime fromStart = from.atStartOfDay();
        LocalDateTime toExclusive = to.plusDays(1).atStartOfDay();

        return closureRepository
                .findByStartAtGreaterThanEqualAndStartAtLessThanOrderByStartAtAsc(fromStart, toExclusive)
                .stream().map(SupportClosureDto.ClosureRow::from)
                .toList();
    }

    @PostMapping("/manual")
    public SupportClosureDto.ManualCreateRes createManual(
            @RequestBody SupportClosureDto.ManualCreateReq req,
            @AuthenticationPrincipal CustomUserDetails user
    ) {

        LocalDateTime startAt = parseDateTimeLocal(req.startAt());
        LocalDateTime endAt = parseDateTimeLocal(req.endAt());
        if (!endAt.isAfter(startAt)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "endAt must be after startAt");
        }

        SupportClosure sc = SupportClosure.createManual(startAt, endAt, req.reason(), user.getId());
        SupportClosure saved = closureRepository.save(sc);

        return new SupportClosureDto.ManualCreateRes(saved.getId());
    }

    @DeleteMapping("/manual/{id}")
    public void deleteManual(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails user
    ) {

        SupportClosure sc = closureRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "closure not found"));

        if (sc.getSource() != SupportClosureSource.MANUAL) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "AUTO closure cannot be deleted");
        }

        closureRepository.delete(sc);
    }

    @PostMapping("/refresh")
    public SupportClosureMaintenanceService.MaintenanceRes refresh(@AuthenticationPrincipal CustomUserDetails user) {
        return maintenanceService.refreshRolling(props.getRollingDays());
    }

    private void requireAdmin(CustomUserDetails user) {
        if (user == null) throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        boolean isAdmin = user.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin) throw new BusinessException(ErrorCode.FORBIDDEN, "admin only");
    }

    private LocalDateTime parseDateTimeLocal(String s) {
        DateTimeFormatter f1 = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
        DateTimeFormatter f2 = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        try { return LocalDateTime.parse(s, f1); }
        catch (Exception ignore) { return LocalDateTime.parse(s, f2); }
    }
}