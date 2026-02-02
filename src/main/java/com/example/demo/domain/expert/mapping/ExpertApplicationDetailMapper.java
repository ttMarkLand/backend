package com.example.demo.domain.expert.mapping;

import com.example.demo.domain.expert.dto.ExpertApplyRequest;
import com.example.demo.domain.expert.entity.ExpertApplicationDetail;
import org.springframework.stereotype.Component;

@Component
public class ExpertApplicationDetailMapper {

    public ExpertApplicationDetail toEntity(ExpertApplyRequest req, String storedAccountNumber) {
        ExpertApplicationDetail d = new ExpertApplicationDetail();
        d.setName(req.getName());
        d.setPhoneNumber(req.getPhoneNumber());
        d.setBankCode(req.getBankCode());
        d.setAccountNumber(storedAccountNumber);
        d.setAccountHolder(req.getAccountHolder());
        d.setAgreePrivacy(Boolean.TRUE.equals(req.getAgreePrivacy()));
        d.setAgreeSettlement(Boolean.TRUE.equals(req.getAgreeSettlement()));
        return d;
    }
}
