package com.example.demo.base.attachment.repository;

import com.example.demo.base.attachment.entity.UploadStagingFile;
import com.example.demo.base.enums.UploadStagingStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;

public interface UploadStagingFileRepository extends JpaRepository<UploadStagingFile, Long> {
    @Query("""
    select f.id
    from UploadStagingFile f
    where f.expiresAt < :now
      and f.status = :status
    order by f.expiresAt asc
""")
    List<Long> findExpiredIds(
            @Param("now") LocalDateTime now,
            @Param("status") UploadStagingStatus status,
            Pageable pageable
    );
}
