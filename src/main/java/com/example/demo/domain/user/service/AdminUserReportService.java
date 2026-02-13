package com.example.demo.domain.user.service;

import com.example.demo.domain.report.entity.UserReportEvidence;
import com.example.demo.domain.report.repository.UserReportEvidenceRepository;
import com.example.demo.domain.user.dto.AdminUserReportDetailRes;
import com.example.demo.domain.user.dto.AdminUserReportHandleReq;
import com.example.demo.domain.user.dto.AdminUserReportListItemRes;
import com.example.demo.domain.user.dto.AdminUserReportSearchCond;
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

    private final UserReportRepository userReportRepository;
    private final UserReportEvidenceRepository userReportEvidenceRepository;

    public AdminUserReportService(
            UserReportRepository userReportRepository,
            UserReportEvidenceRepository userReportEvidenceRepository
    ) {
        this.userReportRepository = userReportRepository;
        this.userReportEvidenceRepository = userReportEvidenceRepository;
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

        userReportRepository.save(r);
    }
}
