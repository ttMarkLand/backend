package com.example.demo.domain.counselor.Dto;

import com.example.demo.domain.counselor.entity.SupportClosure;
import com.example.demo.domain.counselor.entity.SupportClosureSource;

import java.time.LocalDateTime;

public class SupportClosureDto {

    public record ClosureRow(
            Long id,
            LocalDateTime startAt,
            LocalDateTime endAt,
            String reason,
            SupportClosureSource source,
            Long adminId,
            LocalDateTime createdAt
    ) {
        public static ClosureRow from(SupportClosure sc) {
            return new ClosureRow(
                    sc.getId(),
                    sc.getStartAt(),
                    sc.getEndAt(),
                    sc.getReason(),
                    sc.getSource(),
                    sc.getAdminId(),
                    sc.getCreatedAt()
            );
        }
    }

    public record ManualCreateReq(String startAt, String endAt, String reason) {}
    public record ManualCreateRes(Long id) {}
}
