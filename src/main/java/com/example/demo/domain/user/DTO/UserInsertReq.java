package com.example.demo.domain.user.DTO;

import com.example.demo.base.enums.ROLE;
import com.example.demo.domain.auth.entity.UserRoles;
import com.example.demo.domain.user.entity.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record UserInsertReq(
        @NotBlank(message = "이메일은 필수입니다.")
        String email,
        @NotBlank(message = "주소를 입력해 주세요")
        String address,

        String addressDetail,
        @NotBlank(message = "닉네임은 필수입니다.")
        String nickname,

        String password,

        Boolean emailVerified,
        LocalDate birth,
        @NotNull(message = "역할은 필수입니다.")
        ROLE role

) {
    public static User fromUser(
            String email,
            String address,
            String addressDetail,
            String nickname,
            String password,
            LocalDate birth

    ) {
        User user = User.builder()
                .email(email)
                .address(address)
                .addressDetail(addressDetail)
                .nickname(nickname)
                .password(password)
                .birth(birth)
                .build();
        return user;

    }


}

