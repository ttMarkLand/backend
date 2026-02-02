ALTER TABLE `expert_application_detail`
  ADD COLUMN `teaching_languages` VARCHAR(255) NOT NULL DEFAULT '' AFTER `phone_number`,
  ADD COLUMN `teaching_areas`     VARCHAR(255) NOT NULL DEFAULT '' AFTER `teaching_languages`;