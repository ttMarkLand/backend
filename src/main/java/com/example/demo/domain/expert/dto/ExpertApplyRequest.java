package com.example.demo.domain.expert.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 전문가 신청 폼 Request DTO (multipart/form-data)
 *
 * [수신 방식]
 * - Controller에서 @ModelAttribute + @Valid 로 바인딩/검증 -> GlobalExceptionHandler에서 전역 예외처리 추가
 *
 * [프론트 필드 매핑]
 * name / phoneNumber / bankCode / accountNumber / accountHolder
 * agreePrivacy / agreeSettlement / proofFiles
 */
@Getter
@Setter
public class ExpertApplyRequest {
    // 필수 정보
    @NotBlank(message = "이름을 입력해주세요.")
    @Size(max = 100, message = "이름은 100자 이하여야 합니다.")
    private String name;

    @NotBlank(message = "전화번호를 입력해주세요.")
    @Size(max = 20, message = "전화번호를 확인해주세요.")
    private String phoneNumber;

    // 정산 정보
    @NotBlank(message = "은행을 선택해주세요.")
    @Size(max = 30, message = "은행 코드를 확인해주세요.")
    private String bankCode;

    @NotBlank(message = "계좌번호를 입력해주세요.")
    @Size(min = 6, max = 30, message = "계좌번호를 확인해주세요.")
    private String accountNumber;

    @NotBlank(message = "예금주명을 입력해주세요")
    @Size(max = 100, message = "예금주명은 100자 이하여야합니다..")
    private String accountHolder;

    // 정보 처리 동의
    @NotNull(message = "개인정보 처리 동의가 필요합니다.")
    @AssertTrue(message = "개인정보 처리에 동의해야 합니다.")
    private Boolean agreePrivacy;

    @NotNull(message = "정산정보 처리 동의가 필요합니다.")
    @AssertTrue(message = "정산정보 처리에 동의해야 합니다.")
    private Boolean agreeSettlement;

    // 증빙파일 (현재는 받기만 처리하겠습니다.)
    private List<MultipartFile> proofFiles;


}
