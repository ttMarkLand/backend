package com.example.demo.domain.order.expert.repository;

import com.example.demo.domain.order.expert.entity.ExpertApplicationTeachingArea;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ExpertApplicationTeachingAreaRepository
        extends JpaRepository<ExpertApplicationTeachingArea, Long> {

    List<ExpertApplicationTeachingArea> findAllByExpertApplicationId(Long expertApplicationId);

    boolean existsByExpertApplicationId(Long expertApplicationId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from ExpertApplicationTeachingArea x where x.expertApplicationId = :appId")
    int deleteAllByExpertApplicationId(@Param("appId") Long expertApplicationId);
}
