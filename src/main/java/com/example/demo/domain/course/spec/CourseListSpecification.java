package com.example.demo.domain.course.spec;

import com.example.demo.base.enums.LanguageCode;
import com.example.demo.base.enums.Status;
import com.example.demo.domain.course.dto.CourseListPageReq;
import com.example.demo.domain.course.entity.Course;
import com.example.demo.domain.course.entity.LearningSkill;
import com.example.demo.domain.user.entity.User;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.util.Set;

public class CourseListSpecification {

    private CourseListSpecification() {}

    public static Specification<Course> build(CourseListPageReq req) {
        Specification<Course> spec = (root, query, cb) -> cb.conjunction();

        // status filter
        spec = spec.and(hasStatusIn(req.statusFilterEnabled(), req.statuses()));

        // keyword filter
        spec = spec.and(keywordInAll(req.q()));
        spec = spec.and(hasLanguage(req.languageCode()));
        spec = spec.and(hasAnyLearningSkill(req.skills()));

        return spec;
    }

    private static Specification<Course> hasStatusIn(boolean enabled, Set<Status> statuses) {
        return (root, query, cb) -> {
            if (!enabled) return cb.conjunction();
            if (statuses == null || statuses.isEmpty()) return cb.disjunction(); // status를 줬는데 파싱 실패/비었으면 결과 없음
            return root.get("status").in(statuses);
        };
    }

    /**
     * q 검색: courseId(숫자), courseName, creatorNickname(User.nickname)
     */
    private static Specification<Course> keywordInAll(String q) {
        return (root, query, cb) -> {
            if (q == null || q.isBlank()) return cb.conjunction();

            String keyword = q.trim().toLowerCase();
            String like = "%" + keyword + "%";
            String digitsOnly = keyword.replaceAll("\\D", "");

            // Course -> User LEFT JOIN (작성자)
            Join<Course, User> user = root.join("user", JoinType.LEFT);

            var p1 = cb.like(cb.lower(root.get("courseName")), like);
            var p2 = cb.like(cb.lower(user.get("nickname")), like);

            // courseId 숫자 검색
            if (!digitsOnly.isEmpty()) {
                // 정확 매칭 우선(원하면 like로 바꿔도 됨)
                var p3 = cb.equal(root.get("id"), Long.valueOf(digitsOnly));
                return cb.or(p1, p2, p3);
            }

            return cb.or(p1, p2);
        };
    }

    private static Specification<Course> hasLanguage(LanguageCode languageCode) {
        return (root, query, cb) -> {
            if (languageCode == null) return cb.conjunction();
            return cb.equal(root.get("languageCode"), languageCode);
        };
    }

    /**
     * ✅ skills 중 하나라도 매칭되면 포함(OR)
     * - 태그 검색 UX에 일반적으로 맞음
     */
    private static Specification<Course> hasAnyLearningSkill(Set<String> skills) {
        return (root, query, cb) -> {
            if (skills == null || skills.isEmpty()) return cb.conjunction();

            var sq = query.subquery(Long.class);
            var ls = sq.from(LearningSkill.class);

            sq.select(cb.literal(1L))
                    .where(
                            cb.equal(ls.get("courseId"), root.get("id")),
                            cb.lower(ls.get("skill")).in(skills)
                    );

            return cb.exists(sq);
        };
    }
}
