package com.example.demo.domain.course.repository;

import com.example.demo.domain.course.dto.CourseRatingAgg;
import com.example.demo.domain.course.entity.CourseReview;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CourseReviewRepository extends JpaRepository<CourseReview, Long> {

    boolean existsByCourseIdAndUserId(Long courseId, Long userId);

    // 첫 페이지
    @EntityGraph(attributePaths = {"user"})
    @Query("""
        select cr
          from CourseReview cr
         where cr.courseId = :courseId
         order by cr.id desc
    """)
    List<CourseReview> findFirstPage(@Param("courseId") Long courseId, Pageable pageable);

    // 다음 페이지 (커서)
    @EntityGraph(attributePaths = {"user"})
    @Query("""
        select cr
          from CourseReview cr
         where cr.courseId = :courseId
           and cr.id < :cursor
         order by cr.id desc
    """)
    List<CourseReview> findNextPage(@Param("courseId") Long courseId,
                                    @Param("cursor") Long cursor,
                                    Pageable pageable);

    interface Aggregate {
        Long getReviewCount();
        Double getAverageRating();
    }

    @Query("""
        select count(cr) as reviewCount,
               coalesce(avg(cr.star), 0) as averageRating
          from CourseReview cr
         where cr.courseId = :courseId
    """)
    Aggregate aggregateByCourseId(@Param("courseId") Long courseId);

    Optional<CourseReview> findByIdAndCourseId(Long id, Long courseId);

    @Query("""
        select new com.example.demo.domain.course.dto.CourseRatingAgg(
            cr.courseId,
            avg(cr.star),
            count(cr.id)
        )
        from CourseReview cr
        where cr.courseId in :courseIds
        group by cr.courseId
    """)
    List<CourseRatingAgg> aggregateByCourseIds(@Param("courseIds") List<Long> courseIds);
}


