package com.example.demo.domain.counselor.repository;


import com.example.demo.domain.counselor.entity.CounselorAbsence;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CounselorAbsenceRepository extends JpaRepository<CounselorAbsence, Long>, CounselorAbsenceRepositoryCustom {
    List<CounselorAbsence> findAllByCounselorId(Long counselorId);
}
