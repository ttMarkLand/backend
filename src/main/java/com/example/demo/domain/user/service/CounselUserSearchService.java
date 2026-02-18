package com.example.demo.domain.user.service;

import com.example.demo.base.enums.ROLE;
import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.auth.repository.UserRolesRepository;
import com.example.demo.domain.user.dto.CounselUserSearchItemDto;
import com.example.demo.domain.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CounselUserSearchService {
    private final UserRolesRepository userRolesRepository;

    @Transactional(readOnly = true)
    public Page<CounselUserSearchItemDto> search(String email, String address, int page, int size) {

        String normalizedEmail = normalize(email);
        String normalizedAddress = normalize(address);

        if (normalizedEmail == null && normalizedAddress == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "email 또는 address 중 하나는 필수입니다.");
        }

        // address는 LIKE 검색이라 너무 짧으면 풀스캔 위험 -> 최소 길이 제한 권장
        if (normalizedAddress != null && normalizedAddress.length() < 2) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "address 검색어는 2자 이상 입력하세요.");
        }

        ROLE roleUser;
        try {
            roleUser = ROLE.valueOf("ROLE_USER");
        } catch (IllegalArgumentException e) {
            // roles.code 값/enum 불일치면 여기서 바로 터져서 원인 파악 가능
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "ROLE enum에 ROLE_USER가 없습니다. roles.code/ROLE enum 값을 확인하세요.");
        }

        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 50), // size 상한(무한 요청 방지)
                Sort.by(Sort.Direction.DESC, "id")
        );

        Page<User> users = userRolesRepository.searchOnlyRoleUserByEmailOrAddress(
                roleUser,
                normalizedEmail,
                normalizedAddress,
                pageable
        );
        return users.map(CounselUserSearchItemDto::from);
    }

    private String normalize(String v) {
        if (v == null) return null;
        String t = v.trim();
        return t.isEmpty() ? null : t;
    }
}
