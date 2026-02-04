package com.example.demo.domain.course.dto;

import com.example.demo.base.enums.AttPurpose;

public record AttachmentMetaDto(
        Long attId,
        AttPurpose attPurpose,
        String originalFileName,
        String contentType,
        Long fileSizeBytes,
        String checksum
) {}
