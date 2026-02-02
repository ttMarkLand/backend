package com.example.demo.domain.counselor.repository;


import com.example.demo.domain.counselor.entity.CounselorAbsence;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CounselorAbsenceRepositoryRepository extends JpaRepository<CounselorAbsence, Long>, CounselorAbsenceRepositoryCustom {

}
