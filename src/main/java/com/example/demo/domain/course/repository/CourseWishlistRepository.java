package com.example.demo.domain.course.repository;

import com.example.demo.domain.course.entity.CourseWishlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CourseWishlistRepository extends JpaRepository<CourseWishlist, Long> {

    Optional<CourseWishlist> findByUserIdAndCourseId(Long userId, Long courseId);

    boolean existsByUserIdAndCourseId(Long userId, Long courseId);

    void deleteByUserIdAndCourseId(Long userId, Long courseId);

    @Query("""
        select cw.courseId
        from CourseWishlist cw
        where cw.userId = :userId
        order by cw.createdAt desc, cw.id desc
    """)
    List<Long> findCourseIdsByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId);

    @Query("""
        select cw.courseId
        from CourseWishlist cw
        where cw.userId = :userId
          and cw.courseId in :courseIds
    """)
    List<Long> findCourseIdsByUserIdAndCourseIdIn(
            @Param("userId") Long userId,
            @Param("courseIds") List<Long> courseIds
    );
}
