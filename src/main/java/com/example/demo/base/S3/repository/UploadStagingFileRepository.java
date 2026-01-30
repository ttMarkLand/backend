package com.example.demo.base.S3.repository;

import com.example.demo.base.S3.entity.UploadStagingFile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UploadStagingFileRepository extends JpaRepository<UploadStagingFile, Long> {
}
