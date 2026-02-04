package com.example.demo.domain.counselor.repository;


import com.example.demo.domain.counselor.Dto.AbsenceListDto;
import com.example.demo.domain.counselor.entity.CounselorAbsence;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CounselorAbsenceRepositoryRepository extends JpaRepository<CounselorAbsence, Long>, CounselorAbsenceRepositoryCustom {
    List<CounselorAbsence> findAllByCounselorId(Long counselorId);
}
