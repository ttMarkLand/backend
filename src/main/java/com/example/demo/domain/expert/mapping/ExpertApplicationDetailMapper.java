package com.example.demo.domain.expert.mapping;

import com.example.demo.base.config.MapStructConfig;
import com.example.demo.domain.expert.dto.ExpertApplyRequest;
import com.example.demo.domain.expert.entity.ExpertApplicationDetail;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

/*
* ExpertApplicationDetail 매핑 전용 Mapper 인터페이스
* create : ExpertApplyRequest -> ExpertApplicationDetail
* update : 명시된 필드만 부분 업데이트 (나머지는 절대 덮어쓰지 않음)
*
* (보안)
* accountNumber(계좌번호)는 민감정보 -> 요청값 원문 그대로 매핑 금지
* 서비스 레이어에서 마스킹/암호화/정규화 처리를 한 값을 별도 파라미터로 넘겨 세팅
* */
@Mapper(config = MapStructConfig.class)
public interface ExpertApplicationDetailMapper {
    /*
    * 신규 상세 정보 엔티티 생성용
    * expertApplicationId(공유PK)는 여기서 세팅 X
    * 서비스에서 생성한 ExpertApplication의 id를 받은 후 별도로 세팅
    */
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "name", source = "req.name")
    @Mapping(target = "phoneNumber", source = "req.phoneNumber")
    @Mapping(target = "bankCode", source = "req.bankCode")
    @Mapping(target = "accountHolder", source = "req.accountHolder")
    @Mapping(target = "agreePrivacy", source = "req.agreePrivacy")
    @Mapping(target = "agreeSettlement", source = "req.agreeSettlement")
    @Mapping(target = "accountNumber", source = "maskedOrEncryptedAccountNumber")
    ExpertApplicationDetail toEntity(
            ExpertApplyRequest req,
            String maskedOrEncryptedAccountNumber
    );

    // 전문가 신청을 재신청/수정 시 update 용도 (추후 채택 or 삭제)
//    @BeanMapping(ignoreByDefault = true)
//    @Mapping(target = "phoneNumber", source = "req.phoneNumber")
//    @Mapping(target = "bankCode", source = "req.bankCode")
//    @Mapping(target = "accountHolder", source = "req.accountHolder")
//    @Mapping(target = "agreePrivacy", source = "req.agreePrivacy")
//    @Mapping(target = "agreeSettlement", source = "req.agreeSettlement")
//    @Mapping(target = "accountNumber", source = "maskedOrEncryptedAccountNumber")
//    void updateEntity(
//            @MappingTarget ExpertApplicationDetail entity,
//            ExpertApplyRequest req,
//            String maskedOrEncryptedAccountNumber
//    );
}
