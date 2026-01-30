package com.example.demo.base.config.S3;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.sts.StsClient;
import software.amazon.awssdk.services.sts.model.GetCallerIdentityResponse;

@Slf4j
@Service
@RequiredArgsConstructor
public class S3HealthService {

    private final S3Client s3Client;
    private final StsClient stsClient;

    @Value("${aws.s3.bucket}")
    private String bucket;

    public void checkBucket() {
        s3Client.headBucket(HeadBucketRequest.builder().bucket(bucket).build());
        log.info("S3 headBucket OK. bucket={}", bucket);
    }

    public void checkCredentialsAndLog() {
        GetCallerIdentityResponse me = stsClient.getCallerIdentity();
        log.info("STS OK. account={}, arn={}, userId={}", me.account(), me.arn(), me.userId());
    }
}

