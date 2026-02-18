package com.example.demo.domain.user.service;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.report.entity.UserReportEvidence;
import com.example.demo.domain.report.repository.UserReportEvidenceRepository;
import com.example.demo.domain.user.dto.AdminUserReportDetailRes;
import com.example.demo.domain.user.dto.AdminUserReportHandleReq;
import com.example.demo.domain.user.dto.AdminUserReportListItemRes;
import com.example.demo.domain.user.dto.AdminUserReportSearchCond;
import com.example.demo.domain.user.dto.AdminUserRestrictReq;
import com.example.demo.domain.user.entity.UserReport;
import com.example.demo.domain.user.repository.UserReportRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AdminUserReportService {

    private static final String ACTION_SEND_TO_RESTRICTIONS = "SEND_TO_RESTRICTIONS";
    private static final String STATUS_RESOLVED = "RESOLVED";

    private final UserReportRepository userReportRepository;
    private final UserReportEvidenceRepository userReportEvidenceRepository;

    // ✅ C 단계 핵심: 신고 처리 저장 중 “유저 신고”면 제재 생성까지 호출
    private final AdminUserRestrictionService restrictionService;

    public AdminUserReportService(
            UserReportRepository userReportRepository,
            UserReportEvidenceRepository userReportEvidenceRepository,
            AdminUserRestrictionService restrictionService
    ) {
        this.userReportRepository = userReportRepository;
        this.userReportEvidenceRepository = userReportEvidenceRepository;
        this.restrictionService = restrictionService;
    }

    public Page<AdminUserReportListItemRes> getReports(AdminUserReportSearchCond cond, Pageable pageable) {
        return userReportRepository.search(cond, pageable);
    }

    public AdminUserReportDetailRes getReportDetail(Long reportId) {
        UserReport r = userReportRepository.findById(reportId)
                .orElseThrow(() -> new EntityNotFoundException("UserReport not found: " + reportId));

        List<UserReportEvidence> evidences = userReportEvidenceRepository
                .findAllByReportIdOrderByCreatedAtAsc(reportId);

        List<AdminUserReportDetailRes.EvidenceItem> evidenceItems = evidences.stream()
                .map(ev -> new AdminUserReportDetailRes.EvidenceItem(
                        ev.getId(),
                        ev.getReportId(),
                        ev.getTargetType(),
                        ev.getTargetId(),
                        ev.getAuthorId(),
                        ev.getAuthorNickname(),
                        ev.getContentTitle(),
                        ev.getContentText(),
                        ev.getContentUrl(),
                        ev.getAttachmentsJson(),
                        ev.getCreatedAt()
                ))
                .toList();

        String reporterNickname = r.getReporter() != null ? r.getReporter().getNickname() : null;
        String targetNickname = r.getTarget() != null ? r.getTarget().getNickname() : null;

        return new AdminUserReportDetailRes(
                r.getId(),
                r.getStatus(),

                r.getReporterId(),
                reporterNickname,

                r.getTargetId(),
                targetNickname,

                r.getPostId(),
                r.getCourseId(),

                r.getReason(),
                r.getReasonDetail(),
                r.getDescription(),

                r.isPolicyAgreed(),
                r.getPolicyAgreedAt(),

                r.getCreatedIp(),
                r.getUserAgent(),

                r.getCreatedAt(),

                r.getHandledAt(),
                r.getHandledByAdminId(),
                r.getAdminMemo(),
                r.getActionType(),
                r.getActionRefId(),

                evidenceItems
        );
    }

    @Transactional
    public void handleReport(Long reportId, AdminUserReportHandleReq req, Long adminId) {
        UserReport r = userReportRepository.findById(reportId)
                .orElseThrow(() -> new EntityNotFoundException("UserReport not found: " + reportId));

        if (req == null) throw new IllegalArgumentException("request body is required");

        if (req.status() != null && !req.status().isBlank()) {
            r.setStatus(req.status().trim());
        }

        r.setAdminMemo(req.adminMemo());

        if (req.actionType() != null && !req.actionType().isBlank()) {
            r.setActionType(req.actionType().trim());
        } else {
            r.setActionType(null);
        }

        r.setActionRefId(req.actionRefId());

        r.setHandledAt(LocalDateTime.now());
        r.setHandledByAdminId(adminId);

        // =========================================================
        // ✅ C 단계: “유저 신고” + “제재관리로 인계” + “RESOLVED 저장”이면 제재 자동 생성
        // - 유저 신고만: targetId != null && postId == null && courseId == null
        // - restriction payload 필수 검증
        // =========================================================
        boolean isUserReport = r.getTargetId() != null && r.getPostId() == null && r.getCourseId() == null;

        if (ACTION_SEND_TO_RESTRICTIONS.equalsIgnoreCase(r.getActionType())
                && STATUS_RESOLVED.equalsIgnoreCase(r.getStatus())
                && isUserReport) {

            var restriction = req.restriction();
            if (restriction == null) {
                throw new BusinessException(ErrorCode.BAD_REQUEST,
                        "restriction payload is required when actionType=SEND_TO_RESTRICTIONS for USER report");
            }
            if (restriction.sanctionType() == null) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "restriction.sanctionType is required");
            }
            if (restriction.durationDays() == null) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "restriction.durationDays is required");
            }

            // AdminUserRestrictReq는 durationDays가 Integer라 안전 변환
            int days;
            try {
                days = Math.toIntExact(restriction.durationDays());
            } catch (ArithmeticException e) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "restriction.durationDays is too large");
            }
            if (days < 1) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "restriction.durationDays must be >= 1");
            }

            AdminUserRestrictReq restrictReq = new AdminUserRestrictReq(
                    restriction.sanctionType(),
                    days,
                    restriction.reason()
            );

            restrictionService.restrict(r.getTargetId(), restrictReq, adminId);
        }

        userReportRepository.save(r);
    }
}
