package com.example.demo.domain.policy.repository;

import com.example.demo.domain.policy.entity.Policy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface PolicyRepository extends JpaRepository<Policy,Long> {

    @Query("""
select p from Policy p
where p.status = 'PUBLISHED'
  and p.locale = :locale
  and p.effectiveAt <= :now
  and p.effectiveAt = (
    select max(p2.effectiveAt) from Policy p2
    where p2.type = p.type
      and p2.status = 'PUBLISHED'
      and p2.locale = :locale
      and p2.effectiveAt <= :now
  )
""")
    List<Policy> findActiveLatestByLocale(@Param("locale") String locale,
                                          @Param("now") LocalDateTime now);
}
