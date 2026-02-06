package com.example.demo.domain.order.expert.repository;

import com.example.demo.base.enums.Status;
import com.example.demo.domain.order.expert.entity.ExpertApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface AdminExpertApplicationRepository extends Repository<ExpertApplication, Long> {
    @Query("""
                select
                    ea.id as id,
                    ea.status as status,
                    ea.submittedAt as submittedAt,
                    ea.reviewedAt as reviewedAt,
                    d.name as applicantName,
                    d.phoneNumber as applicantPhoneNumber
                from ExpertApplication ea
                join ExpertApplicationDetail d
                  on d.expertApplicationId = ea.id
                where (:status is null or ea.status = :status)
                  and (
                    :q is null or trim(:q) = ''
                    or d.name like concat('%', :q, '%')
                    or d.phoneNumber like concat('%', :q, '%')
                  )
                order by ea.submittedAt desc
            """)
    Page<AdminExpertApplicationListRow> findAdminList(
            @Param("status") Status status,
            @Param("q") String q,
            Pageable pageable
    );

}
