package com.example.demo.domain.expert.dto;

import jakarta.validation.constraints.*;

import java.util.List;

/*
 전문가 신청 폼 Request Dto (application/json)

 presigned 업로드 방식 전제
 - 파일 자체는 S3로 PUT 업로드
 - 본 신청 요청에서는 업로드 결과를 식별할 stagingId 목록만 전달
 - Controller 에서 @RequestBody + @Valid로 검증하는 형태
*/

public record ExpertApplyReq(
        @NotBlank(message = "이메일을 입력해주세요.")
        @Email(message = "올바른 이메일 형식이 아닙니다.")
        @Size(max = 255, message = "이메일을 확인해주세요.")
        String email,

        @NotBlank(message = "전화번호를 입력해주세요.")
        @Size(max = 20, message = "전화번호를 확인해주세요.")
        String phoneNumber,

        @NotEmpty(message = "수업 가능 언어를 1개 이상 선택해주세요.")
        List<@NotBlank(message = "수업 가능 언어 값이 선택되지 않았습니다.") String> teachingLanguages,

        @NotEmpty(message = "수업 가능 영역을 1개 이상 선택해주세요.")
        List<@NotBlank(message = "수업 가능 영역이 선택되지 않았습니다.") String> teachingAreas,

        @NotBlank(message = "은행을 선택해주세요.")
        @Size(max = 30, message = "은행 코드를 확인해주세요.")
        String bankCode,

        @NotBlank(message = "계좌번호를 입력해주세요.")
        @Size(min = 6, max = 30, message = "계좌번호를 확인해주세요.")
        String accountNumber,

        @NotBlank(message = "예금주명을 입력해주세요.")
        @Size(max = 100, message = "예금주명은 100자 이하여야합니다.")
        String accountHolder,

        @NotNull(message = "개인정보 처리 동의가 필요합니다.")
        @AssertTrue(message = "개인정보 처리에 동의해야 합니다.")
        Boolean agreePrivacy,

        @NotNull(message = "정산정보 처리 동의가 필요합니다.")
        @AssertTrue(message = "정산정보 처리에 동의해야 합니다.")
        Boolean agreeSettlement,

        @NotEmpty(message = "증빙파일을 1개 이상 첨부해주세요.")
        @Size(max = 5, message = "증빙파일은 최대 5개까지 첨부 가능합니다.")
        List<@NotNull(message = "증빙파일 stagingId가 누락되었습니다.") Long> proofStagingIds
) {
}