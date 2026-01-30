CREATE TABLE `upload_staging_files` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `upload_by` bigint NOT NULL,
  `storage_provider` varchar(30) NOT NULL,
  `s3_key` varchar(768) NOT NULL,
  `content_type` varchar(100) NOT NULL,
  `file_size_bytes` bigint NOT NULL,
  `checksum` varchar(128) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `expires_at` datetime(6),
  `original_file_name` varchar(255) NOT NULL,

  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_upload_staging_files_s3_key` (`s3_key`),

  KEY `idx_upload_staging_files_upload_by` (`upload_by`),
  KEY `idx_upload_staging_files_expires_at` (`expires_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


ALTER TABLE `upload_staging_files`
  ADD CONSTRAINT `fk_upload_staging_files_user`
  FOREIGN KEY (`upload_by`)
  REFERENCES `users` (`id`)
  ON DELETE RESTRICT
  ON UPDATE RESTRICT;