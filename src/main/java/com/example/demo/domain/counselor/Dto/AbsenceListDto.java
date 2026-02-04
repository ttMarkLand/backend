package com.example.demo.domain.counselor.Dto;

import com.example.demo.domain.counselor.entity.CounselorAbsence;
import lombok.*;
import java.time.LocalDateTime;

@Getter
@Builder
public class AbsenceListDto {

    private Long id;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private String reason;
    private String status;      // PENDING, APPROVED, REJECTED
    private String rejectReason;

    public static AbsenceListDto from(CounselorAbsence entity) {
        return AbsenceListDto.builder()
                .id(entity.getId())
                .startAt(entity.getStartAt())
                .endAt(entity.getEndAt())
                .reason(entity.getReason())
                .status(entity.getStatus().name())
                .rejectReason(entity.getRejectReason())
                .build();
    }
}
