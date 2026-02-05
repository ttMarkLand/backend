package com.example.demo.domain.course.repository;

import com.example.demo.domain.course.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course,Long> {

    @Query("select c from Course c join fetch c.user u order by c.createdAt desc")
    List<Course> findAllWithUserOrderByCreatedAtDesc();
}
