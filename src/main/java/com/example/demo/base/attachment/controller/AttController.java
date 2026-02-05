package com.example.demo.base.attachment.controller;


import com.example.demo.base.attachment.dto.UploadBulkDeleteReq;
import com.example.demo.base.attachment.dto.UploadChangeStatusReq;
import com.example.demo.base.attachment.dto.UploadPresignReq;
import com.example.demo.base.attachment.dto.UploadPresignRes;
import com.example.demo.base.attachment.service.AttService;
import com.example.demo.base.attachment.service.AttachmentDownloadService;
import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.course.dto.PresignDownloadReq;
import com.example.demo.domain.course.dto.PresignDownloadRes;
import com.example.demo.domain.expert.entity.ExpertAtt;
import com.example.demo.domain.expert.repository.ExpertAttRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/attachment")
@Slf4j
public class AttController {

    private final AttService attService;
    private final AttachmentDownloadService attachmentDownloadService;
    private final ExpertAttRepository expertAttRepository;


    @PostMapping("/presign")
    public UploadPresignRes presign(@RequestBody @Valid UploadPresignReq req,
                                    @AuthenticationPrincipal CustomUserDetails user) {
        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "login required");
        }
        Long id = user.getId();
        return attService.presign(req, id);
    }

    @PostMapping("/status")
    public void changeStatus(@RequestBody @Valid UploadChangeStatusReq req) {
        attService.changeStatus(req);
    }

    @DeleteMapping("/staging/{stagingId}")
    public ResponseEntity<Void> deleteStaging(@PathVariable Long stagingId) {
        attService.deleteStaging(stagingId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/staging/bulk-delete")
    public ResponseEntity<Void> bulkDelete(@RequestBody @Valid UploadBulkDeleteReq req) {
        attService.bulkDelete(req.stagingIds());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/presign-download")
    public ResponseEntity<PresignDownloadRes> presignDownload(@RequestBody PresignDownloadReq req) {
        return ResponseEntity.ok(attachmentDownloadService.presignDownload(req));
    }
}
