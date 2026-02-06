package com.example.demo.domain.user.entity;


import com.example.demo.base.entity.BaseTimeEntity;
import com.example.demo.base.enums.OAuthProvider;
import jakarta.persistence.*;
import lombok.*;


import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@ToString
@Entity
@Table(name = "users")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
/* 사용자 */
public class User extends BaseTimeEntity {
    /*
    //    변수명                내용                                        규격                 제약조건
    //    id                   PK                                          BIGINT              PK, Auto Increment
    //    email                로그인 ID (이메일, 로컬/소셜 공통 식별자)          VARCHAR(100)        NOT NULL, UNIQUE
    //    password             비밀번호 (로컬 로그인용, 소셜은 NULL)              VARCHAR(255)        NULL
    //    nickname             유저 닉네임                                  VARCHAR(50)         NOT NULL, UNIQUE
    //    birth                생년월일                                     DATE                NULL
    //    status               계정 상태 (ACTIVE/SUSPEND/WITHDRAWN/DORMANT) VARCHAR(20)         NOT NULL DEFAULT 'ACTIVE'
    //    address              큰 주소 (도로명 주소)                          VARCHAR(255)        NULL
    //    address_detail       상세 주소                                    VARCHAR(255)        NULL
    //    provider             소셜 로그인 제공자 (GOOGLE, KAKAO 등, 로컬은 NULL) VARCHAR(20)         NULL
    //    provider_user_id     소셜 식별 ID (sub 등)                         VARCHAR(255)        NULL
    //    email_verified_at    이메일 인증 일시                              DATETIME            NULL
    //    password_updated_at  비밀번호 변경 일시                             DATETIME            NULL
    //    linked_at            소셜 계정 연동 일시                            DATETIME            NULL
    //    last_login_at        마지막 로그인 일시                             DATETIME            NULL
    //    created_at           생성일                                      DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP
    //    updated_at           수정일                                      DATETIME            NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE
    //    deleted_at           탈퇴일 (개인정보 보관 기간 경과 후 삭제용)          DATETIME            NULL
    */
    // 일반 로그인
    @Column(name = "email", nullable = false, length = 100, unique = true)
    private String email;

    @Column(name = "password", length = 255)
    private String password;

    @Column(name = "password_updated_at", nullable = false)
    private LocalDateTime passwordUpdatedAt;

    // TODO: emailVerified 추가

    @Column(name = "email_verified_at")
    private LocalDateTime emailVerifiedAt;

    // 소셜 로그인
    @Enumerated(EnumType.STRING)
    @Column(name = "provider", length = 20)
    private OAuthProvider provider;
    @Column(name = "provider_user_id", length = 255)
    private String providerUserId;

    @Column(name = "linked_at", nullable = false)
    private LocalDateTime linkedAt = LocalDateTime.now();


    // 유저 정보
    @Column(name = "nickname", nullable = false, unique = true, length = 50)
    private String nickname;

    @Column(name = "birth")
    private LocalDate birth;

    @Column(name = "status", nullable = false, length = 20)
    private String status = "ACTIVE";

    @Column(name = "address") // length 속성 default가 255임.
    private String address;

    @Column(name = "address_detail") // length 속성 default가 255임.
    private String addressDetail;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    @Builder
    public User(String email, String password, LocalDateTime passwordUpdatedAt, LocalDateTime emailVerifiedAt, OAuthProvider provider, String providerUserId, LocalDateTime linkedAt, String nickname, LocalDate birth, String status, String address, String addressDetail, LocalDateTime deletedAt, LocalDateTime lastLoginAt) {
        this.email = email;
        this.password = password;
        this.passwordUpdatedAt = passwordUpdatedAt;
        this.emailVerifiedAt = emailVerifiedAt;
        this.provider = provider;
        this.providerUserId = providerUserId;
        this.linkedAt = linkedAt;
        this.nickname = nickname;
        this.birth = birth;
        this.status = status;
        this.address = address;
        this.addressDetail = addressDetail;
        this.deletedAt = deletedAt;
        this.lastLoginAt = lastLoginAt;
    }

    @PrePersist
    void prePersist() {
        // DB default에 의존하지 않도록 JPA에서도 보장
        if (passwordUpdatedAt == null) {
            passwordUpdatedAt = LocalDateTime.now();
        }
    }

    public void updateSocialInfo(OAuthProvider provider, String providerUserId) {
        this.provider = provider;
        this.providerUserId = providerUserId;
        linkedAt = LocalDateTime.now();
    }

/*  [comments]
1. 소셜로그인으로 회원가입 시 기본정보만 이곳에 저장되고 소셜로그인 관련 정보는 user_oauth_accounts 테이블에 저장됨.
2. 로컬로그인(ID, PW)과 소셜로그인(API) 둘다 사용가능하려면 password는 null 허용이어야 함. ← 소셜로그인은 PW 안쓰기 때문.
3. 계정 탈퇴시 계정을 바로 삭제하는 것이 아니라 개인정보 보관기간 지나면(ex: 1년) deleted_at 컬럼 기준으로 삭제.
 */
}
