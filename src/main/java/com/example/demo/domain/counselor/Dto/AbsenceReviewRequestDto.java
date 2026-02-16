package com.example.demo.domain.counselor.Dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class AbsenceReviewRequestDto {

    @NotNull
    private Long absenceId;

    @NotNull
    private Boolean approved; // true=승인, false=반려

    @Size(max = 255)
    private String rejectReason; // 반려 시 필수(서비스에서 검증)
}
