package com.example.demo.domain.counselor.controller;

import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.counselor.Dto.AbsenceAdminListDto;
import com.example.demo.domain.counselor.Dto.AbsenceListDto;
import com.example.demo.domain.counselor.Dto.AbsenceRequestDto;
import com.example.demo.domain.counselor.Dto.AbsenceReviewRequestDto;
import com.example.demo.domain.counselor.entity.AbsenceStatus;
import com.example.demo.domain.counselor.service.CounselorAbsenceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/counselor")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
public class CounselorController {

    private final CounselorAbsenceService absenceService;

    @PostMapping("/request_holiday")
    public ResponseEntity<Void> requestHoliday(@AuthenticationPrincipal CustomUserDetails user,
                                               @Valid @RequestBody AbsenceRequestDto dto){
        // 로그인 컨트롤러가 DB정보랑 클라이언트 정보 비교해서 일치하면 유저의 로그인을 승인하고 토큰 발급.
        // 유저의 토큰 정보를 가지고 컨트롤러&서비스가 동작하기 전에 JWT 인증 Filter가 토큰 인터럽트해서 검증.
        // ** UserDetails : Spring Security가 기본으로 제공하는 양식. 이거에 맞춰야 Spring Security가 인식함. **
        // JWT 인증 Filter가 토큰의 payload를 UserDetails 양식에 커스터마이징해서 담은게 CustomUserDetails 클래스.
        Long myId = user.getId();

        absenceService.createAbsence(myId, dto);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/selectAllRequest")
    public List<AbsenceListDto> findAllRequests(@AuthenticationPrincipal CustomUserDetails user) {
        Long myId = user.getId();
        return absenceService.selectAllRequests(myId);
    }

    // 관리자(마스터) : 휴무 신청 전체 조회
    @PreAuthorize("hasAuthority('ROLE_ADMIN_MASTER')") // 최고관리자만
    @GetMapping("/admin/absenceRequests")
    public List<AbsenceAdminListDto> findAllRequestsForAdmin(
            @AuthenticationPrincipal CustomUserDetails user,
            @RequestParam(required = false) AbsenceStatus status
    ){
        return absenceService.selectAllRequestsForAdmin(status);
    }

    // 관리자(마스터) : 휴무 승인/반려
    @PreAuthorize("hasAuthority('ROLE_ADMIN_MASTER')") // 최고관리자만
    @PostMapping("/reviewAbsence")
    public ResponseEntity<Void> reviewAbsence(
            @AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody AbsenceReviewRequestDto dto
    ){
        Long adminId = user.getId();

        boolean approved = Boolean.TRUE.equals(dto.getApproved());
        absenceService.reviewAbsence(dto.getAbsenceId(), adminId, approved, dto.getRejectReason());

        return ResponseEntity.ok().build();
    }
}
