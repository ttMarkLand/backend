package com.example.demo.domain.user.repository;

import com.example.demo.domain.user.dto.AdminUserReportListItemRes;
import com.example.demo.domain.user.dto.AdminUserReportSearchCond;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class UserReportAdminQueryRepositoryImpl implements UserReportAdminQueryRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Page<AdminUserReportListItemRes> search(AdminUserReportSearchCond cond, Pageable pageable) {
        String baseFrom = " from UserReport r " +
                " left join r.reporter rep " +
                " left join r.target tgt ";

        Map<String, Object> params = new HashMap<>();
        String where = buildWhere(cond, params);

        String select =
                "select new com.example.demo.domain.user.dto.AdminUserReportListItemRes(" +
                        " r.id, " +
                        " r.status, " +
                        " r.reporterId, " +
                        " rep.nickname, " +
                        " r.targetId, " +
                        " tgt.nickname, " +
                        " r.postId, " +
                        " r.courseId, " +
                        " r.reason, " +
                        " r.reasonDetail, " +
                        " r.createdAt, " +
                        " r.handledAt, " +
                        " r.handledByAdminId " +
                        ")";

        String orderBy = buildOrderBy(pageable);

        TypedQuery<AdminUserReportListItemRes> contentQuery =
                em.createQuery(select + baseFrom + where + orderBy, AdminUserReportListItemRes.class);

        for (Map.Entry<String, Object> e : params.entrySet()) {
            contentQuery.setParameter(e.getKey(), e.getValue());
        }

        contentQuery.setFirstResult((int) pageable.getOffset());
        contentQuery.setMaxResults(pageable.getPageSize());

        List<AdminUserReportListItemRes> content = contentQuery.getResultList();

        TypedQuery<Long> countQuery =
                em.createQuery("select count(r.id)" + baseFrom + where, Long.class);

        for (Map.Entry<String, Object> e : params.entrySet()) {
            countQuery.setParameter(e.getKey(), e.getValue());
        }

        long total = countQuery.getSingleResult();

        return new PageImpl<>(content, pageable, total);
    }

    private String buildWhere(AdminUserReportSearchCond cond, Map<String, Object> params) {
        List<String> predicates = new ArrayList<>();

        if (cond != null) {
            if (hasText(cond.status())) {
                predicates.add(" r.status = :status ");
                params.put("status", cond.status());
            }
            if (cond.reporterId() != null) {
                predicates.add(" r.reporterId = :reporterId ");
                params.put("reporterId", cond.reporterId());
            }
            if (cond.targetId() != null) {
                predicates.add(" r.targetId = :targetId ");
                params.put("targetId", cond.targetId());
            }
            if (cond.postId() != null) {
                predicates.add(" r.postId = :postId ");
                params.put("postId", cond.postId());
            }
            if (cond.courseId() != null) {
                predicates.add(" r.courseId = :courseId ");
                params.put("courseId", cond.courseId());
            }
            if (cond.from() != null) {
                predicates.add(" r.createdAt >= :from ");
                params.put("from", cond.from());
            }
            if (cond.to() != null) {
                predicates.add(" r.createdAt <= :to ");
                params.put("to", cond.to());
            }

            if (hasText(cond.q())) {
                String q = cond.q().trim();

                Long qLong = tryParseLong(q);
                if (qLong != null) {
                    predicates.add(
                            " (r.id = :qLong or r.reporterId = :qLong or r.targetId = :qLong or r.postId = :qLong or r.courseId = :qLong) "
                    );
                    params.put("qLong", qLong);
                } else {
                    predicates.add(
                            " (" +
                                    " lower(r.reason) like :qLike " +
                                    " or lower(r.reasonDetail) like :qLike " +
                                    " or lower(r.description) like :qLike " +
                                    " or lower(rep.nickname) like :qLike " +
                                    " or lower(tgt.nickname) like :qLike " +
                                    ") "
                    );
                    params.put("qLike", "%" + q.toLowerCase() + "%");
                }
            }
        }

        if (predicates.isEmpty()) return "";
        return " where " + String.join(" and ", predicates);
    }

    private String buildOrderBy(Pageable pageable) {
        if (pageable == null || pageable.getSort() == null || pageable.getSort().isUnsorted()) {
            return " order by r.createdAt desc ";
        }

        List<String> orders = new ArrayList<>();
        for (Sort.Order o : pageable.getSort()) {
            String prop = o.getProperty();
            String dir = o.isAscending() ? "asc" : "desc";

            String mapped;
            if ("reportId".equals(prop) || "id".equals(prop)) mapped = "r.id";
            else if ("createdAt".equals(prop)) mapped = "r.createdAt";
            else if ("handledAt".equals(prop)) mapped = "r.handledAt";
            else if ("status".equals(prop)) mapped = "r.status";
            else if ("reporterNickname".equals(prop)) mapped = "rep.nickname";
            else if ("targetNickname".equals(prop)) mapped = "tgt.nickname";
            else mapped = "r.createdAt";

            orders.add(mapped + " " + dir);
        }

        if (orders.isEmpty()) return " order by r.createdAt desc ";
        return " order by " + String.join(", ", orders) + " ";
    }

    private boolean hasText(String s) {
        return s != null && !s.trim().isEmpty();
    }

    private Long tryParseLong(String s) {
        try {
            return Long.parseLong(s);
        } catch (Exception e) {
            return null;
        }
    }
}
