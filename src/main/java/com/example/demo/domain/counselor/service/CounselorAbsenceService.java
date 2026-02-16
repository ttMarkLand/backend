package com.example.demo.domain.counselor.service;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.counselor.Dto.AbsenceAdminListDto;
import com.example.demo.domain.counselor.Dto.AbsenceListDto;
import com.example.demo.domain.counselor.Dto.AbsenceRequestDto;
import com.example.demo.domain.counselor.entity.AbsenceHalfType;
import com.example.demo.domain.counselor.entity.AbsenceLeaveType;
import com.example.demo.domain.counselor.entity.AbsenceStatus;
import com.example.demo.domain.counselor.entity.CounselorAbsence;
import com.example.demo.domain.counselor.repository.CounselorAbsenceRepository;
import com.example.demo.domain.counselor.repository.CounselorProfileRepository;
import com.example.demo.domain.counselor.repository.SupportClosureRepository;
import com.example.demo.domain.user.entity.User;
import com.example.demo.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CounselorAbsenceService {

    private final CounselorAbsenceRepository absenceRepository;
    private final CounselorProfileRepository profileRepository;
    private final SupportClosureRepository supportClosureRepository;
    private final UserRepository userRepository;

    private static final LocalTime OPEN_TIME = LocalTime.of(9,0);
    private static final LocalTime CLOSE_TIME = LocalTime.of(18,0);

    // 반차 기준 시간(원하는 기준으로 바꾸면 됨)
    private static final LocalTime HALF_AM_END = LocalTime.of(13,0);
    private static final LocalTime HALF_PM_START = LocalTime.of(14,0);

    // 상담사 휴무 신청
    @Transactional
    public Long createAbsence(Long counselorId, AbsenceRequestDto dto) {

        // 1) 상담사 존재 검증
        if(!profileRepository.existsById(counselorId)){
            throw new BusinessException(ErrorCode.BAD_REQUEST,"존재하지 않는 상담사입니다.");
        }

        // 2) 날짜 유효성(종료일 < 시작일 방지)
        LocalDate startDate = dto.getStartDate();
        LocalDate endDate = dto.getEndDate();
        if (startDate.isAfter(endDate)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "종료일이 시작일보다 빠를 수 없습니다.");
        }

        // 3) leaveType에 따라 startAt/endAt 계산
        LocalDateTime startAt;
        LocalDateTime endAt;

        if (dto.getStartDate() == null || dto.getEndDate() == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "시작일/종료일은 필수입니다.");
        }

        if (dto.getLeaveType() == AbsenceLeaveType.HALF) {
            // 반차는 하루만 허용(일반적인 정책)
            if (!startDate.equals(endDate)) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "반차는 시작일과 종료일이 같은 날이어야 합니다.");
            }
            if (dto.getHalfType() == null) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "반차는 오전/오후 선택이 필요합니다.");
            }

            if (dto.getHalfType() == AbsenceHalfType.AM) {
                startAt = startDate.atTime(OPEN_TIME);
                endAt = startDate.atTime(HALF_AM_END);
            } else { // PM
                startAt = startDate.atTime(HALF_PM_START);
                endAt = startDate.atTime(CLOSE_TIME);
            }

        } else { // ANNUAL
            startAt = startDate.atTime(OPEN_TIME);
            endAt = endDate.atTime(CLOSE_TIME);
        }

        // 안전장치
        if (startAt.isAfter(endAt)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "종료 시간이 시작 시간보다 빠를 수 없습니다.");
        }

        // 4) 기존 휴무와 겹침 체크
        boolean hasOverlap = absenceRepository.existsByCounselorIdAndDateRange(
                counselorId, startAt, endAt
        );
        if (hasOverlap){
            throw new BusinessException(ErrorCode.CONFLICT,"이미 신청한 휴무와 날짜가 중복됩니다.");
        }

        // 5) 저장
        CounselorAbsence absence = CounselorAbsence.builder()
                .counselorId(counselorId)
                .startAt(startAt)
                .endAt(endAt)
                .reason(dto.getReason())
                .status(AbsenceStatus.PENDING)
                .build();

        return absenceRepository.save(absence).getId();
    }

    // 관리자 : 휴무 신청 목록 조회
    @Transactional(readOnly = true)
    public List<AbsenceAdminListDto> selectAllRequestsForAdmin(AbsenceStatus status) {

        List<CounselorAbsence> list = absenceRepository.findAll();

        // counselorId 목록 -> users 한번에 조회 (N+1 방지)
        // 휴무 목록 1쿼리 + users 일괄조회 1쿼리로 끝남
        List<Long> counselorIds = list.stream()
                .map(CounselorAbsence::getCounselorId)
                .distinct()
                .toList();

        Map<Long, String> nickById = userRepository.findAllById(counselorIds).stream()
                .collect(Collectors.toMap(User::getId, User::getNickname));

        return list.stream()
                .filter(a -> status == null || a.getStatus() == status)
                .sorted((a, b) -> b.getStartAt().compareTo(a.getStartAt()))
                .map(a -> AbsenceAdminListDto.from(
                        a,
                        nickById.getOrDefault(a.getCounselorId(), "(알 수 없음)")
                ))
                .toList();
    }

    // 관리자 : 휴무 승인/반려(Status 변경해야함. + adminId Insert)
    @Transactional
    public void reviewAbsence(Long absenceId, Long adminId, boolean isApproved, String rejectReason){

        CounselorAbsence absence = absenceRepository.findById(absenceId)
                .orElseThrow(() -> new BusinessException(ErrorCode.BAD_REQUEST,"해당 휴무 신청 내역이 없습니다."));

        // 이미 처리된 건 재처리 방지
        if (absence.getStatus() != AbsenceStatus.PENDING) {
            throw new BusinessException(ErrorCode.CONFLICT, "이미 처리된 휴무 신청입니다.");
        }

        // 반려 사유 검증
        if (!isApproved) {
            if (rejectReason == null || rejectReason.trim().isEmpty()) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "반려 시 반려 사유는 필수입니다.");
            }
            if (rejectReason.length() > 255) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "반려 사유는 255자 이하여야 합니다.");
            }
        }

        if(isApproved){
            absence.setStatus(AbsenceStatus.APPROVED);
            absence.setAdminId(adminId);
            absence.setRejectReason(null);
        } else{
            absence.setStatus(AbsenceStatus.REJECTED);
            absence.setAdminId(adminId);
            absence.setRejectReason(rejectReason.trim());
        }
        // save 불필요 (JPA dirty checking)
    }

    // 상담사 휴무 신청 내역 가져오기
    public List<AbsenceListDto> selectAllRequests(Long counselorId){
        // 상담사 프로필 존재 여부 검증
        if(!profileRepository.existsById(counselorId)){
            throw new BusinessException(ErrorCode.BAD_REQUEST,"존재하지 않는 상담사입니다.");
        }

        List<CounselorAbsence> list = absenceRepository.findAllByCounselorId(counselorId);
        return list.stream()
                .map(AbsenceListDto::from)
                .toList();
    }

    // 오늘이 영업일인지 확인(주말+휴무일 테이블)
    public boolean isServiceDay(LocalDate date){
        DayOfWeek day = date.getDayOfWeek();
        if(day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) return false;
        return !supportClosureRepository.existsByStartAtLessThanEqualAndEndAtGreaterThanEqual(date, date);
    }

    public boolean isOperatingTime(LocalTime time){
        return !time.isBefore(OPEN_TIME) && !time.isAfter(CLOSE_TIME);
    }
}
