package com.example.demo.domain.counselor.repository;

import com.example.demo.domain.counselor.entity.SupportClosure;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface SupportClosureRepository extends JpaRepository<SupportClosure, Long> {
    boolean existsByOffDate(LocalDate date);
}
