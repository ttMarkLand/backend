package com.example.demo.domain.expert.service;

import com.example.demo.base.enums.Status;
import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.expert.dto.AdminExpertApplicationDetailRes;
import com.example.demo.domain.expert.dto.AdminExpertApplicationListItemRes;
import com.example.demo.domain.expert.dto.AdminExpertAttachmentRes;
import com.example.demo.domain.expert.entity.ExpertApplication;
import com.example.demo.domain.expert.entity.ExpertApplicationDetail;
import com.example.demo.domain.expert.entity.ExpertAtt;
import com.example.demo.domain.expert.repository.AdminExpertApplicationListRow;
import com.example.demo.domain.expert.repository.AdminExpertApplicationRepository;
import com.example.demo.domain.expert.repository.ExpertApplicationDetailRepository;
import com.example.demo.domain.expert.repository.ExpertApplicationRepository;
import com.example.demo.domain.expert.repository.ExpertAttRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminExpertApplicationService {

    private final AdminExpertApplicationRepository adminRepo;

    private final ExpertApplicationRepository applicationRepo;
    private final ExpertApplicationDetailRepository detailRepo;
    private final ExpertAttRepository attRepo;

    // ✅ 추가: teachingLanguages/Areas 매핑 테이블 조회용
    private final ExpertApplicationTeachingMappingService teachingMappingService;

    // ✅ 추가: 승인 시 user_roles에 ROLE_INSTRUCTOR 부여용
    @PersistenceContext
    private EntityManager em;

    /**
     * 관리자 목록 조회 (상태 + 검색 + 페이징)
     * - 검색 범위: 이름/전화번호(신청 스냅샷)
     *
     * NOTE:
     * - teachingLanguages/Areas는 3단계 매핑테이블 도입 예정이라 목록에서는 비워둠.
     *   (목록에서도 보여줘야 하면 adminRepo projection을 확장해서 CSV를 받아 split하면 됨)
     */
    public Page<AdminExpertApplicationListItemRes> getAdminList(Status status, String q, Pageable pageable) {
        Page<AdminExpertApplicationListRow> page = adminRepo.findAdminList(status, q, pageable);

        return page.map(row -> new AdminExpertApplicationListItemRes(
                row.getId(),
                row.getStatus(),
                row.getSubmittedAt(),
                row.getReviewedAt(),
                row.getApplicantName(),
                row.getApplicantPhoneNumber(),
                List.of(),
                List.of()
        ));
    }

    /**
     * 관리자 상세 조회
     */
    public AdminExpertApplicationDetailRes getAdminDetail(Long applicationId) {
        ExpertApplication app = applicationRepo.findById(applicationId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "신청 내역을 찾을 수 없습니다."));

        ExpertApplicationDetail detail = detailRepo.findById(applicationId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "신청 상세 정보를 찾을 수 없습니다."));

        // 첨부 목록은 정렬해서 내려주는 게 프론트 UX에 더 좋음
        List<ExpertAtt> atts = attRepo.findAllByExpertApplicationId(applicationId).stream()
                .sorted(Comparator.comparing(ExpertAtt::getCreatedAt)) // createdAt ASC
                .toList();

        // ✅ 1순위: 매핑 테이블에서 조회
        // ✅ 2순위: (기존 데이터 호환) CSV 컬럼 fallback
        List<String> teachingLanguages = teachingMappingService.getTeachingLanguageCodes(applicationId);
        if (teachingLanguages.isEmpty()) {
            teachingLanguages = splitCsv(detail.getTeachingLanguages());
        }

        List<String> teachingAreas = teachingMappingService.getTeachingAreaCodes(applicationId);
        if (teachingAreas.isEmpty()) {
            teachingAreas = splitCsv(detail.getTeachingAreas());
        }

        return new AdminExpertApplicationDetailRes(
                app.getId(),
                app.getStatus(),
                app.getSubmittedAt(),
                app.getReviewedAt(),

                app.getUserId(),
                detail.getName(),
                detail.getPhoneNumber(),

                teachingLanguages,
                teachingAreas,

                detail.getBankCode(),
                maskAccountNumber(detail.getAccountNumber()),
                detail.getAccountHolder(),

                detail.isAgreePrivacy(),
                detail.isAgreeSettlement(),

                app.getReviewerAdminId(),
                app.getRejectReason(),

                atts.stream().map(this::toAttachmentRes).toList()
        );
    }

    /**
     * 승인 처리
     * - PENDING만 가능
     */
    @Transactional
    public void approve(Long applicationId, Long reviewerAdminId) {
        if (reviewerAdminId == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        }

        ExpertApplication app = applicationRepo.findById(applicationId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "신청 내역을 찾을 수 없습니다."));

        if (app.getStatus() != Status.PENDING) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "대기 상태의 신청만 승인할 수 있습니다.");
        }

        app.setStatus(Status.APPROVED);
        app.setReviewedAt(LocalDateTime.now());
        app.setReviewerAdminId(reviewerAdminId);
        app.setRejectReason(null);

        // ✅ 승인 시 ROLE_INSTRUCTOR(role_id=2) 부여 (중복 방지)
        Long userId = app.getUserId();
        if (userId != null) {
            em.createNativeQuery("""
                INSERT INTO user_roles (user_id, role_id, granted_at)
                SELECT :userId, :roleId, NOW()
                WHERE NOT EXISTS (
                  SELECT 1 FROM user_roles WHERE user_id = :userId AND role_id = :roleId
                )
            """)
                    .setParameter("userId", userId)
                    .setParameter("roleId", 2L) // ROLE_INSTRUCTOR
                    .executeUpdate();
        }

        // 3단계(특기 언어/영역 매핑테이블)에서 여기 hook 추가
        // syncExpertMappingsOnApproved(applicationId);
        // save() 호출 없이도 트랜잭션 종료 시 변경감지로 업데이트됨
    }

    /**
     * 반려 처리
     * - PENDING만 가능
     * - reason 필수, DB 컬럼 길이(200) 고려
     */
    @Transactional
    public void reject(Long applicationId, Long reviewerAdminId, String reason) {
        if (reviewerAdminId == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        }

        ExpertApplication app = applicationRepo.findById(applicationId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "신청 내역을 찾을 수 없습니다."));

        if (app.getStatus() != Status.PENDING) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "대기 상태의 신청만 반려할 수 있습니다.");
        }

        String r = (reason == null) ? "" : reason.trim();
        if (r.isBlank()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "반려 사유는 필수입니다.");
        }
        if (r.length() > 200) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "반려 사유는 200자 이내로 입력해주세요.");
        }

        app.setStatus(Status.REJECTED);
        app.setReviewedAt(LocalDateTime.now());
        app.setReviewerAdminId(reviewerAdminId);
        app.setRejectReason(r);
        // save() 호출 없이도 트랜잭션 종료 시 변경감지로 업데이트됨
    }

    private AdminExpertAttachmentRes toAttachmentRes(ExpertAtt att) {
        return new AdminExpertAttachmentRes(
                att.getId(),
                att.getOriginalFileName(),
                att.getContentType(),
                att.getFileSizeBytes(),
                att.getS3Key(),
                att.getChecksum(),
                att.getCreatedAt()
        );
    }

    /**
     * CSV("a,b,c") -> List<String>
     */
    private List<String> splitCsv(String csv) {
        if (csv == null) return List.of();
        String s = csv.trim();
        if (s.isEmpty()) return List.of();

        return Arrays.stream(s.split(","))
                .map(String::trim)
                .filter(v -> !v.isEmpty())
                .distinct()
                .toList();
    }

    /**
     * 계좌번호 마스킹
     * - 팀에서 이미 쓰는 마스킹 규칙이 있으면 그 로직으로 교체 추천
     */
    private String maskAccountNumber(String raw) {
        if (raw == null) return null;
        String s = raw.trim();
        if (s.isEmpty()) return s;

        if (s.length() <= 2) return "**";
        String tail = s.substring(s.length() - 2);
        return "*".repeat(Math.max(0, s.length() - 2)) + tail;
    }
}
