package com.example.demo.domain.counselor.service;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.counselor.Dto.AbsenceListDto;
import com.example.demo.domain.counselor.Dto.AbsenceRequestDto;
import com.example.demo.domain.counselor.entity.AbsenceStatus;
import com.example.demo.domain.counselor.entity.CounselorAbsence;
import com.example.demo.domain.counselor.repository.CounselorAbsenceRepositoryRepository;
import com.example.demo.domain.counselor.repository.CounselorProfileRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CounselorAbsenceService {

    private final CounselorAbsenceRepositoryRepository absenceRepository;
    private final CounselorProfileRepository profileRepository;

    // 상담사 휴무 신청
    @Transactional
    public Long createAbsence(Long counselorId, AbsenceRequestDto dto) {
        // 1. 날짜 유효성 검사(시작일이 종료일보다 앞설 수 없음)
        if(dto.getStartAt().isAfter(dto.getEndAt())){
            throw new BusinessException(ErrorCode.BAD_REQUEST, "종료일이 시작일보다 빠를 수 없습니다.");
        }

        // 2. 상담사 프로필 존재 여부 검증
        if(!profileRepository.existsById(counselorId)){
            throw new BusinessException(ErrorCode.BAD_REQUEST,"존재하지 않는 상담사입니다.");
        }

        // 3. 이미 신청한 내 휴무와 겹치는지 확인
        boolean hasOverlap = absenceRepository.existsByCounselorIdAndDateRange(
                counselorId, dto.getStartAt(), dto.getEndAt()
        );

        if (hasOverlap){
            throw new BusinessException(ErrorCode.CONFLICT,"이미 신청한 휴무와 날짜가 중복됩니다.");
        }

        // 4. 저장하기
        CounselorAbsence absence = CounselorAbsence.builder()
                .counselorId(counselorId)
                .startAt(dto.getStartAt())
                .endAt((dto.getEndAt()))
                .reason(dto.getReason())
                .status(AbsenceStatus.PENDING)
                .build();
        return absenceRepository.save(absence).getId();
    }

    // 관리자 : 휴무 승인/반려(Status 변경해야함. + adminId Insert)
    @Transactional
    public void reviewAbsence(Long absenceId, Long adminId, boolean isApproved, String rejectReason){
        // 휴무 신청 내역이 존재하는지 확인
        CounselorAbsence absence = absenceRepository.findById(absenceId)
                .orElseThrow(() -> new BusinessException(ErrorCode.BAD_REQUEST,"해당 휴무 신청 내역이 없습니다."));

        if(isApproved){
            // 승인 처리
            absence.setStatus((AbsenceStatus.APPROVED));
            absence.setAdminId(adminId);
            absence.setRejectReason(null);
        } else{
            absence.setStatus((AbsenceStatus.REJECTED));
            absence.setAdminId(adminId);
            absence.setRejectReason(rejectReason);
        }

        // JPAsave 불필요, 메소드 타입도 void임.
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
}
