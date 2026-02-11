package com.example.demo.domain.report.service;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.board.entity.Post;
import com.example.demo.domain.report.dto.CreateReportReq;
import com.example.demo.domain.report.dto.CreateReportRes;
import com.example.demo.domain.report.entity.UserReportEvidence;
import com.example.demo.domain.report.mapper.ReportEvidenceMapper;
import com.example.demo.domain.report.mapper.ReportMapper;
import com.example.demo.domain.report.repository.UserReportEvidenceRepository;
import com.example.demo.domain.user.entity.User;
import com.example.demo.domain.user.entity.UserReport;
import com.example.demo.domain.user.repository.UserReportRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final UserReportRepository userReportRepository;
    private final UserReportEvidenceRepository evidenceRepository;

    @PersistenceContext
    private final EntityManager em;

    // 유저 신고 접수 (타유저/게시물/강의)
    @Transactional
    public CreateReportRes createReport(CreateReportReq req, Long reporterId, String createdIp, String userAgent) {
        // 1. 입력 검증
        ReportValidator.validateCreate(req);

        // 2. now()는 서비스에서 확정
        LocalDateTime now = LocalDateTime.now();

        // 3. UserReport 저장
        UserReport report = ReportMapper.toEntity(req, reporterId, createdIp, userAgent, now);
        UserReport saved = userReportRepository.save(report);

        // 4. Evidence 스냅샷 생성 + 저장
        EvidenceSnapshot snapshot = buildSnapshot(req);

        UserReportEvidence evidence = ReportEvidenceMapper.toEntity(
                saved.getId(),
                snapshot.targetType,
                snapshot.targetId,
                snapshot.authorId,
                snapshot.authorNickname,
                snapshot.contentTitle,
                snapshot.contentText,
                snapshot.contentUrl,
                snapshot.attachmentsJson,
                now // 요구사항: created_at은 서비스 now()로
        );
        evidenceRepository.save(evidence);

        // 5. 응답
        return ReportMapper.toCreateRes(saved);
    }

    // 스냅샷 생성 (증거 보존)
    private EvidenceSnapshot buildSnapshot(CreateReportReq req) {
        String targetType = normalizeUpper(req.targetType());

        return switch (targetType) {
            case "USER" -> snapshotUser(req.targetId());
            case "POST" -> snapshotPost(req.postId());
            case "COURSE" -> snapshotCourse(req.courseId());
            default -> throw new BusinessException(ErrorCode.VALIDATION_ERROR, "targetType이 올바르지 않습니다.");
        };
    }

    private EvidenceSnapshot snapshotUser(Long targetId) {
        if (targetId == null) throw new BusinessException(ErrorCode.VALIDATION_ERROR, "USER 신고는 targetId가 필요합니다.");

        User u = em.find(User.class, targetId);
        if (u == null) throw new BusinessException(ErrorCode.USER_NOT_FOUND, "신고 대상 유저를 찾을 수 없습니다.");

        EvidenceSnapshot s = new EvidenceSnapshot();
        s.targetType = "USER";
        s.targetId = targetId;

        // author는 "신고 대상" 자체로 설정
        s.authorId = u.getId();
        s.authorNickname = safe(u.getNickname());

        // USER 신고는 컨텐츠가 없으니 title/text/url은 공란 처리
        s.contentTitle = null;
        s.contentText = null;
        s.contentUrl = null;

        // 첨부 증거(스크린샷 등) 업로드가 붙으면 그때 JSON으로 채우기 (02/11 작성)
        s.attachmentsJson = null;

        return s;
    }

    private EvidenceSnapshot snapshotPost(Long postId) {
        if (postId == null) throw new BusinessException(ErrorCode.VALIDATION_ERROR, "POST 신고는 postId가 필요합니다.");

        Post p = em.find(Post.class, postId); // Post PK는 @AttributeOverride로 post_id 매핑되어 있으니 find 가능
        if (p == null) throw new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "신고 대상 게시물을 찾을 수 없습니다.");

        EvidenceSnapshot s = new EvidenceSnapshot();
        s.targetType = "POST";
        s.targetId = postId;

        s.authorId = p.getAuthorId();
        s.authorNickname = (p.getAuthor() != null ? safe(p.getAuthor().getNickname()) : null);

        s.contentTitle = safe(p.getTitle());
        s.contentText = safe(p.getContent());

        // URL은 프론트 라우팅 정책이 확정되면 생성 (지금은 null 유지)
        s.contentUrl = null;

        s.attachmentsJson = null;
        return s;
    }

    private EvidenceSnapshot snapshotCourse(Long courseId) {
        if (courseId == null) throw new BusinessException(ErrorCode.VALIDATION_ERROR, "COURSE 신고는 courseId가 필요합니다.");

        throw new BusinessException(
                ErrorCode.COURSE_NOT_FOUND,
                "COURSE 스냅샷 생성을 위해 Course 엔티티 타입/필드 매핑이 필요합니다. (Course 엔티티 경로를 확정해 주세요)"
        );
    }

    // helpers
    private static String normalizeUpper(String s) {
        if (s == null) return null;
        String t = s.trim();
        if (t.isEmpty()) return null;
        return t.toUpperCase(Locale.ROOT);
    }

    private static String safe(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    /**
     * Evidence 생성에 필요한 스냅샷 데이터 묶음 (서비스 내부 전용)
     * - DTO 패키지에 두지 않고 서비스 내부에서만 사용
     */
    private static final class EvidenceSnapshot {
        private String targetType;
        private Long targetId;

        private Long authorId;
        private String authorNickname;

        private String contentTitle;
        private String contentText;
        private String contentUrl;

        private String attachmentsJson;
    }
}
