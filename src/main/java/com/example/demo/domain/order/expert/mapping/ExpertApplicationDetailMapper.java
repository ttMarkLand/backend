package com.example.demo.domain.order.expert.mapping;

import com.example.demo.domain.order.expert.dto.ExpertApplyReq;
import com.example.demo.domain.order.expert.entity.ExpertApplicationDetail;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ExpertApplicationDetailMapper {

    public ExpertApplicationDetail toEntity(ExpertApplyReq req, String storedAccountNumber) {
        ExpertApplicationDetail d = new ExpertApplicationDetail();

        // record accessor 사용
        d.setName(req.name());
        d.setPhoneNumber(req.phoneNumber());

        d.setBankCode(req.bankCode());
        d.setAccountNumber(storedAccountNumber);
        d.setAccountHolder(req.accountHolder());

        d.setAgreePrivacy(Boolean.TRUE.equals(req.agreePrivacy()));
        d.setAgreeSettlement(Boolean.TRUE.equals(req.agreeSettlement()));

        // V10 추가 컬럼(권장: CSV join)
        d.setTeachingLanguages(joinCsv(req.teachingLanguages()));
        d.setTeachingAreas(joinCsv(req.teachingAreas()));

        return d;
    }

    private String joinCsv(List<String> values) {
        if (values == null || values.isEmpty()) return "";
        return values.stream()
                .map(String::trim)
                .filter(v -> !v.isBlank())
                .collect(Collectors.joining(","));
    }
}
