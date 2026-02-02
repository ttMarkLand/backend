ALTER TABLE `upload_staging_files`
  ADD COLUMN `status` VARCHAR(20) NOT NULL DEFAULT 'PRESIGNED'
  AFTER `checksum`;