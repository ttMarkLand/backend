package com.example.demo.domain.entitlement.repository;

import com.example.demo.domain.course.dto.CourseEntitledAgg;
import com.example.demo.domain.entitlement.entity.UserEntitlementAccess;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserEntitlementAccessRepository extends JpaRepository<UserEntitlementAccess, Long> {
    Optional<UserEntitlementAccess> findByCourseIdAndUserId(Long courseId, Long userId);

    Optional<UserEntitlementAccess> findByOrderItemId(Long orderItemId);

    List<UserEntitlementAccess> findByUserId(Long userId);

    boolean existsByCourseIdAndUserId(Long courseId, Long userId);

    @Query("""
                select new com.example.demo.domain.course.dto.CourseEntitledAgg(
                    uea.courseId,
                    count(uea.id)
                )
                from UserEntitlementAccess uea
                where uea.courseId in :courseIds
                group by uea.courseId
            """)
    List<CourseEntitledAgg> countByCourseIds(@Param("courseIds") List<Long> courseIds);

    void deleteByOrderItemId(Long id);
}


