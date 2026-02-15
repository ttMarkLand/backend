package com.example.demo.domain.counselor.Dto;

import com.example.demo.domain.counselor.entity.CounselorAbsence;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class AbsenceAdminListDto {

    private Long id;
    private Long counselorId;

    @JsonProperty("counselorNickname")
    private String counselorNickname;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private String reason;
    private String status;
    private Long adminId;
    private String rejectReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // nickname을 외부에서 주입받는 형태로 변경(배치 조회용)
    public static AbsenceAdminListDto from(CounselorAbsence entity, String counselorNickname) {
        return AbsenceAdminListDto.builder()
                .id(entity.getId())
                .counselorId(entity.getCounselorId())
                .counselorNickname(counselorNickname)
                .startAt(entity.getStartAt())
                .endAt(entity.getEndAt())
                .reason(entity.getReason())
                .status(entity.getStatus().name())
                .adminId(entity.getAdminId())
                .rejectReason(entity.getRejectReason())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
