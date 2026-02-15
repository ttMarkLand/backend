package com.example.demo.domain.counselor.Dto;

import com.example.demo.domain.counselor.entity.AbsenceHalfType;
import com.example.demo.domain.counselor.entity.AbsenceLeaveType;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@NoArgsConstructor
public class AbsenceRequestDto {

    @NotNull
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @NotNull
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    @NotNull
    private AbsenceLeaveType leaveType; // ANNUAL / HALF

    private AbsenceHalfType halfType;   // HALF일 때만 필요 (AM/PM)

    private String reason;
}
