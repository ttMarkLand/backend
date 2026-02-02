package com.example.demo.base.attachment.repository;

import com.example.demo.base.attachment.entity.UploadStagingFile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UploadStagingFileRepository extends JpaRepository<UploadStagingFile, Long> {
}
