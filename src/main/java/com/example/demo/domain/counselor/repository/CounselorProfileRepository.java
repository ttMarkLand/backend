package com.example.demo.domain.counselor.repository;

import com.example.demo.domain.counselor.entity.CounselorProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CounselorProfileRepository extends JpaRepository<CounselorProfile, Long> {
}
