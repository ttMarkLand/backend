package com.example.demo.domain.course.repository;

import com.example.demo.domain.course.entity.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long>, JpaSpecificationExecutor<Course> {

    // 기존 list()용 (유지)
    @Query("""
        select c
        from Course c
        left join fetch c.user u
        order by c.createdAt desc, c.id desc
    """)
    List<Course> findAllWithUserOrderByCreatedAtDesc();

    // ✅ pageList()용: user N+1 방지
    @Override
    @EntityGraph(attributePaths = {"user"})
    Page<Course> findAll(Specification<Course> spec, Pageable pageable);
}
