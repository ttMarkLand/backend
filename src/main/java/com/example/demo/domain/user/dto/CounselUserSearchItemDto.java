package com.example.demo.domain.user.dto;

import com.example.demo.domain.user.entity.User;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Builder
public class CounselUserSearchItemDto {
    private Long id;
    private String email;
    private String nickname;
    private LocalDate birth;
    private String status;

    private String address;
    private String addressDetail;      // 표시용
    private LocalDateTime createdAt;   // 표시용

    private LocalDateTime lastLoginAt;

    public static CounselUserSearchItemDto from(User u) {
        return CounselUserSearchItemDto.builder()
                .id(u.getId())
                .email(u.getEmail())
                .nickname(u.getNickname())
                .birth(u.getBirth())
                .status(u.getStatus())
                .address(u.getAddress())
                .addressDetail(u.getAddressDetail())
                .createdAt(u.getCreatedAt())
                .lastLoginAt(u.getLastLoginAt())
                .build();
    }
}
