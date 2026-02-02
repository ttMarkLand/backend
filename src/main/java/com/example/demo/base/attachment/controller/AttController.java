package com.example.demo.base.attachment.controller;


import com.example.demo.base.attachment.dto.UploadBulkDeleteReq;
import com.example.demo.base.attachment.dto.UploadChangeStatusReq;
import com.example.demo.base.attachment.dto.UploadPresignReq;
import com.example.demo.base.attachment.dto.UploadPresignRes;
import com.example.demo.base.attachment.service.AttService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/attachment")
public class AttController {

    private final AttService attService;

    @PostMapping("/presign")
    public UploadPresignRes presign(@RequestBody @Valid UploadPresignReq req) {
        return attService.presign(req);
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
}
