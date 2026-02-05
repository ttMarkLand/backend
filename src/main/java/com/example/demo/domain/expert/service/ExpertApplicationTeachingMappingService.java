package com.example.demo.domain.expert.service;

import com.example.demo.domain.expert.entity.ExpertApplicationTeachingArea;
import com.example.demo.domain.expert.entity.ExpertApplicationTeachingLanguage;
import com.example.demo.domain.expert.repository.ExpertApplicationTeachingAreaRepository;
import com.example.demo.domain.expert.repository.ExpertApplicationTeachingLanguageRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Expert 신청서의 teachingLanguages / teachingAreas 매핑 테이블 전용 헬퍼 서비스
 *
 * 목표:
 * - 기존 ExpertApplicationService.apply()에서 "딱 1~2줄 호출"만 추가할 수 있게 역할을 분리
 * - 매핑 저장 로직(중복 제거/trim/null 제거/치환)을 한 곳에서 관리
 * - 승인 시점 동기화(delete & insert)에도 재사용 가능하도록 "replace" 형태 제공
 */
@Service
@RequiredArgsConstructor
public class ExpertApplicationTeachingMappingService {

    private final ExpertApplicationTeachingLanguageRepository teachingLanguageRepository;
    private final ExpertApplicationTeachingAreaRepository teachingAreaRepository;

    /**
     * 매핑을 "추가(insert)"로만 저장한다.
     * - 최초 신청 저장 직후 호출 용도
     * - (중복/공백/NULL 정리 후) saveAll
     */
    @Transactional
    public void insertMappings(Long expertApplicationId, Collection<String> teachingLanguages, Collection<String> teachingAreas) {
        if (expertApplicationId == null) return;

        List<String> langs = normalizeCodes(teachingLanguages);
        List<String> areas = normalizeCodes(teachingAreas);

        if (!langs.isEmpty()) {
            List<ExpertApplicationTeachingLanguage> entities = langs.stream()
                    .map(code -> ExpertApplicationTeachingLanguage.of(expertApplicationId, code))
                    .toList();
            teachingLanguageRepository.saveAll(entities);
        }

        if (!areas.isEmpty()) {
            List<ExpertApplicationTeachingArea> entities = areas.stream()
                    .map(code -> ExpertApplicationTeachingArea.of(expertApplicationId, code))
                    .toList();
            teachingAreaRepository.saveAll(entities);
        }
    }

    /**
     * 매핑을 "완전 동기화(delete & insert)" 한다.
     * - 승인 시점에 expert 스킬로 복사하기 전, 신청서 매핑 자체를 다시 정리할 때도 사용 가능
     * - 신청 수정/재제출 정책이 생겨도 그대로 재사용 가능
     */
    @Transactional
    public void replaceMappings(Long expertApplicationId, Collection<String> teachingLanguages, Collection<String> teachingAreas) {
        if (expertApplicationId == null) return;

        // 기존 매핑 제거
        teachingLanguageRepository.deleteAllByExpertApplicationId(expertApplicationId);
        teachingAreaRepository.deleteAllByExpertApplicationId(expertApplicationId);

        // 신규 매핑 insert
        insertMappings(expertApplicationId, teachingLanguages, teachingAreas);
    }

    /**
     * 조회 편의 메서드: applicationId로 codes만 리스트로 반환
     * - 관리자 상세/유저 조회 응답 구성 시 사용
     */
    @Transactional(Transactional.TxType.SUPPORTS)
    public List<String> getTeachingLanguageCodes(Long expertApplicationId) {
        if (expertApplicationId == null) return List.of();
        return teachingLanguageRepository.findAllByExpertApplicationId(expertApplicationId).stream()
                .map(ExpertApplicationTeachingLanguage::getLanguageCode)
                .filter(Objects::nonNull)
                .toList();
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public List<String> getTeachingAreaCodes(Long expertApplicationId) {
        if (expertApplicationId == null) return List.of();
        return teachingAreaRepository.findAllByExpertApplicationId(expertApplicationId).stream()
                .map(ExpertApplicationTeachingArea::getAreaCode)
                .filter(Objects::nonNull)
                .toList();
    }

    /**
     * 공통 정리 규칙:
     * - null 제거
     * - trim
     * - 빈 문자열 제거
     * - 중복 제거 (입력 순서 유지)
     */
    private List<String> normalizeCodes(Collection<String> raw) {
        if (raw == null || raw.isEmpty()) return List.of();

        // LinkedHashSet: 중복 제거 + 입력 순서 유지
        Set<String> set = new LinkedHashSet<>();

        for (String s : raw) {
            if (s == null) continue;
            String v = s.trim();
            if (v.isEmpty()) continue;
            set.add(v);
        }

        return new ArrayList<>(set);
    }
}
