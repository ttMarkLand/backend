package com.example.demo.domain.course.service;

import com.example.demo.base.attachment.entity.UploadStagingFile;
import com.example.demo.base.attachment.repository.UploadStagingFileRepository;
import com.example.demo.base.attachment.service.AttService;
import com.example.demo.base.enums.AttPurpose;
import com.example.demo.base.enums.UploadStagingStatus;
import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.course.dto.ChapterDto;
import com.example.demo.domain.course.dto.CourseApplyReq;
import com.example.demo.domain.course.entity.*;
import com.example.demo.domain.course.repository.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CourseApplyService {

    private final AttService attService;
    private final CourseRepository courseRepo;
    private final CourseAttRepository courseAttRepo;
    private final CoursesCurriculumRepository courseCurriculumRepo;
    private final CourseSectionRepository courseSectionRepo;
    private final UploadStagingFileRepository uploadStagingFileRepo;
    private final LearningSkillRepository learningSkillRepository;
    private final CourseRequestRepository courseRequestRepository;

    @Transactional
    public void apply(@Valid CourseApplyReq req, Long id) {

        Course course = courseRepo.save(
                Course.builder()
                        .userId(id)
                        .price(req.course().price())
                        .courseName(req.course().courseName())
                        .description(req.course().description())
                        .languageCode(req.course().languageCode())
                        .build()
        );

        int totalUnits = 0;

        courseRequestRepository.save(
                CourseRequest.builder()
                        .courseId(course.getId())
                        .price(course.getPrice())
                        .userId(id)
                        .build()
        );

        for (String skill : req.course().learningSkills()) {
            if (skill == null) continue;
            learningSkillRepository.save(
                    LearningSkill.builder()
                            .courseId(course.getId())
                            .skill(skill)
                            .build()
            );
        }

        // 썸네일
        Long thumbnailStagingId = req.attachments().thumbnailStagingId();
        if (thumbnailStagingId == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "thumbnailStagingId is required");
        }

        UploadStagingFile thumb = uploadStagingFileRepo.findById(thumbnailStagingId)
                .orElseThrow(() -> new BusinessException(ErrorCode.FILE_NOT_FOUND));

        if (thumb.getStatus() != UploadStagingStatus.UPLOADED) {
            throw new BusinessException(ErrorCode.CONFLICT, "thumbnail not uploaded: " + thumbnailStagingId);
        }
        String thumbChecksum = thumb.getChecksum();
        if (thumbChecksum == null || thumbChecksum.isBlank()) {
            throw new BusinessException(ErrorCode.CONFLICT, "thumbnail checksum missing: " + thumbnailStagingId);
        }

        // S3: staging -> upload
        String thumbUploadKey = attService.moveStagingToUpload(thumb.getS3Key());

        // course_att 저장 (썸네일)
        courseAttRepo.save(
                CourseAtt.builder()
                        .courseId(course.getId())
                        .coursesCurriculumId(null)
                        .s3Key(thumbUploadKey)
                        .contentType(thumb.getContentType())
                        .fileSizeBytes(thumb.getFileSizeBytes())
                        .originalFileName(thumb.getOriginalFileName())
                        .storageProvider(thumb.getStorageProvider())
                        .attPurpose(AttPurpose.COURSE_THUMBNAIL)
                        .checksum(thumbChecksum)
                        .build()
        );

        // staging row 삭제
        uploadStagingFileRepo.deleteById(thumbnailStagingId);


        // 인트로 비디오
        Long introVideoStagingId = req.attachments().introVideoStagingId();
        if (introVideoStagingId == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "introVideoStagingId is required");
        }

        UploadStagingFile intro = uploadStagingFileRepo.findById(introVideoStagingId)
                .orElseThrow(() -> new BusinessException(ErrorCode.FILE_NOT_FOUND));

        if (intro.getStatus() != UploadStagingStatus.UPLOADED) {
            throw new BusinessException(ErrorCode.CONFLICT, "intro video not uploaded: " + introVideoStagingId);
        }
        String introChecksum = intro.getChecksum();
        if (introChecksum == null || introChecksum.isBlank()) {
            throw new BusinessException(ErrorCode.CONFLICT, "intro video checksum missing: " + introVideoStagingId);
        }

        // S3: staging -> upload
        String introUploadKey = attService.moveStagingToUpload(intro.getS3Key());
        
        Integer introDurationSec = intro.getDurationSec();
        if (introDurationSec == null || introDurationSec <= 0) {
            throw new BusinessException(ErrorCode.CONFLICT, "intro video durationSec missing: " + introVideoStagingId);
        }

        // course_att 저장 (인트로)
        courseAttRepo.save(
                CourseAtt.builder()
                        .courseId(course.getId())
                        .coursesCurriculumId(null)
                        .s3Key(introUploadKey)
                        .contentType(intro.getContentType())
                        .fileSizeBytes(intro.getFileSizeBytes())
                        .originalFileName(intro.getOriginalFileName())
                        .storageProvider(intro.getStorageProvider())
                        .attPurpose(AttPurpose.COURSE_INTRO_VIDEO)
                        .checksum(introChecksum)
                        .durationSec(introDurationSec)
                        .build()
        );

        // staging row 삭제
        uploadStagingFileRepo.deleteById(introVideoStagingId);

        for (ChapterDto chapter : req.chapters()) {

            CourseSections courseSection = courseSectionRepo.save(
                    CourseSections.builder()
                            .courseId(course.getId())
                            .title(chapter.title())
                            .sortOrder(chapter.order())
                            .build()
            );

            Long i = 1L;

            for (Long attid : chapter.contentStagingIds()) {

                UploadStagingFile uploadStagingFile = uploadStagingFileRepo.findById(attid)
                        .orElseThrow(() -> new BusinessException(ErrorCode.FILE_NOT_FOUND));

                if (uploadStagingFile.getStatus() != UploadStagingStatus.UPLOADED) {
                    throw new BusinessException(ErrorCode.CONFLICT, "staging not uploaded: " + attid);
                }

                String checksum = uploadStagingFile.getChecksum();
                if (checksum == null || checksum.isBlank()) {
                    throw new BusinessException(ErrorCode.CONFLICT, "checksum missing for stagingId=" + attid);
                }

                String title = normalizeCurriculumTitle(uploadStagingFile.getOriginalFileName());
                CoursesCurriculum curriculum = courseCurriculumRepo.save(
                        CoursesCurriculum.builder()
                                .courseSectionId(courseSection.getId())
                                .title(title)
                                .sortOrder(i)
                                .build()
                );
                i++;

                totalUnits++;

                // S3: staging -> upload (copy 즉시, delete는 afterCommit)
                String uploadKey = attService.moveStagingToUpload(uploadStagingFile.getS3Key());


                Integer durationSec = uploadStagingFile.getDurationSec();
                if (durationSec == null || durationSec <= 0) {
                    throw new BusinessException(ErrorCode.CONFLICT, "video durationSec missing for stagingId=" + attid);
                }

                courseAttRepo.save(
                        CourseAtt.builder()
                                .courseId(course.getId()) //
                                .s3Key(uploadKey) // uploadKey 저장
                                .coursesCurriculumId(curriculum.getId())
                                .contentType(uploadStagingFile.getContentType())
                                .fileSizeBytes(uploadStagingFile.getFileSizeBytes())
                                .originalFileName(uploadStagingFile.getOriginalFileName())
                                .storageProvider(uploadStagingFile.getStorageProvider())
                                .attPurpose(AttPurpose.COURSE_VIDEO)
                                .checksum(checksum)
                                .durationSec(durationSec)
                                .build()
                );

                //  staging row는 트랜잭션 안에서 삭제 (롤백되면 복구됨)
                uploadStagingFileRepo.deleteById(attid);

            }
        }

        course.setTotalUnitsCount(totalUnits);
    }

    private static String normalizeCurriculumTitle(String originalFileName) {
        if (originalFileName == null) return "영상";

        // 혹시 경로가 섞여 들어오면 파일명만 추출 (Windows/Unix 모두)
        String name = originalFileName.replace("\\", "/");
        int slash = name.lastIndexOf('/');
        if (slash >= 0) name = name.substring(slash + 1);

        name = name.trim();

        // 확장자 제거: 마지막 '.' 기준 (intro.final.mp4 -> intro.final)
        int dot = name.lastIndexOf('.');
        if (dot > 0) {
            name = name.substring(0, dot);
        }

        // 공백 정리 (연속 공백 -> 1개)
        name = name.replaceAll("\\s+", " ").trim();

        return name.isBlank() ? "영상" : name;
    }
}
