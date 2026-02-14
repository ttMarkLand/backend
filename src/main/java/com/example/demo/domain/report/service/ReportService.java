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
import com.example.demo.domain.course.entity.Course;
import com.example.demo.domain.user.repository.UserReportRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final UserReportRepository userReportRepository;
    private final UserReportEvidenceRepository evidenceRepository;

    @PersistenceContext
    private EntityManager em;

    // 유저 신고 접수 (타유저/게시물/강의)
    @Transactional
    public CreateReportRes createReport(CreateReportReq req, Long reporterId, String createdIp, String userAgent) {
        // 1. 입력 검증
        ReportValidator.validateCreate(req);

        // 2. now()는 서비스에서 확정
        LocalDateTime now = LocalDateTime.now();

        // 3. UserReport 저장
        UserReport report = ReportMapper.toEntity(req, reporterId, createdIp, userAgent, now);

        // ✅ (권장) dedupeKey 계산/세팅: "같은 날 동일 신고" 중복 방지
        // - 명명/흐름 변경 없이 '추가'만.
        // - UserReport에 setDedupeKey가 없다면 여기서 컴파일 에러 날 수 있음.
        try {
            String targetType = normalizeUpper(req.targetType());
            Long targetId = resolveTargetId(req, targetType);
            String reason = normalizeUpper(req.reason());
            String dedupeKey = buildDedupeKey(reporterId, targetType, targetId, reason, now.toLocalDate());
            // setter가 존재한다는 전제
            report.setDedupeKey(dedupeKey);
        } catch (Exception ignore) {
            // dedupeKey는 "권장" 기능이므로, 예외가 나도 신고 기능 자체가 죽지 않게 방어
        }

        UserReport saved;
        try {
            saved = userReportRepository.save(report);
        } catch (DataIntegrityViolationException e) {
            // UNIQUE(dedupe_key) 충돌 시: 중복 신고로 간주
            throw new BusinessException(ErrorCode.CONFLICT, "이미 동일한 신고가 접수되었습니다.");
        }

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

        // ✅ (권장) 관리자 화면에서 바로 이동 가능한 URL(상대경로)
        s.contentUrl = "/users/" + targetId;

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

        // ✅ (권장) 관리자 화면에서 바로 이동 가능한 URL(상대경로)
        s.contentUrl = "/community/posts/" + postId;

        s.attachmentsJson = null;
        return s;
    }

    private EvidenceSnapshot snapshotCourse(Long courseId) {
        if (courseId == null) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "COURSE 신고는 courseId가 필요합니다.");
        }

        Course c = em.find(Course.class, courseId);
        if (c == null) {
            throw new BusinessException(ErrorCode.COURSE_NOT_FOUND, "신고 대상 강의를 찾을 수 없습니다.");
        }

        EvidenceSnapshot s = new EvidenceSnapshot();
        s.targetType = "COURSE";
        s.targetId = courseId;

        // 강의 작성자
        s.authorId = c.getUserId();
        s.authorNickname = (c.getUser() != null ? safe(c.getUser().getNickname()) : null);

        // 강의 제목/설명
        s.contentTitle = safe(c.getCourseName());
        s.contentText = safe(c.getDescription());

        // ✅ (권장) 관리자 화면에서 바로 이동 가능한 URL(상대경로)
        s.contentUrl = "/courses/" + courseId;

        s.attachmentsJson = null;
        return s;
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

    // ✅ dedupeKey helpers (추가)
    private static Long resolveTargetId(CreateReportReq req, String targetType) {
        if (targetType == null) return null;
        return switch (targetType) {
            case "USER" -> req.targetId();
            case "POST" -> req.postId();
            case "COURSE" -> req.courseId();
            default -> null;
        };
    }

    private static String buildDedupeKey(Long reporterId,
                                         String targetType,
                                         Long targetId,
                                         String reasonUpper,
                                         LocalDate date) {
        if (reporterId == null || targetType == null || targetId == null || reasonUpper == null || date == null) {
            return null;
        }

        String ymd = date.format(DateTimeFormatter.BASIC_ISO_DATE); // yyyyMMdd
        String raw = reporterId + "|" + targetType + "|" + targetId + "|" + reasonUpper + "|" + ymd;

        String hash = sha256Hex(raw);
        return "RPT|" + ymd + "|" + hash;
    }

    private static String sha256Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return input;
        }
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
