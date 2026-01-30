package com.example.demo.base.S3.service;




import com.example.demo.base.S3.repository.UploadStagingFileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import software.amazon.awssdk.services.s3.presigner.S3Presigner;



@Service
@RequiredArgsConstructor
public class UploadStagingService {

    private final S3Presigner s3Presigner;
    private final UploadStagingFileRepository uploadStagingFileRepository;

    @Value("${aws.s3.bucket}")
    private String bucket;




}
