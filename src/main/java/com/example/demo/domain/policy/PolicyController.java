package com.example.demo.domain.policy;

import com.example.demo.domain.policy.DTO.PolicyDetailRes;
import com.example.demo.domain.policy.service.PolicyService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/policies")
@AllArgsConstructor
public class PolicyController {
    private final PolicyService policyService;


    @GetMapping("/{id}")
    public ResponseEntity<?> showPolicies(@PathVariable Long id){

        PolicyDetailRes pol = policyService.Policies(id);

        return ResponseEntity.ok().body(pol);

    }

    @GetMapping("/active")
    public ResponseEntity<?> ActivePolicy(){
        List<PolicyDetailRes> pol = policyService.Actived();

        return ResponseEntity.ok().body(pol);
    }



}
