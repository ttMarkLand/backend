package com.example.demo.base.config.s3;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;

@Component
@Profile("localstack")
public class S3BucketInitializer implements ApplicationRunner {
    private final S3Client s3Client;
    private final AwsS3Properties props;


    public S3BucketInitializer(S3Client s3Client, AwsS3Properties props) {
        this.s3Client = s3Client;
        this.props = props;
    }


    @Override
    public void run(ApplicationArguments args) {
        String bucket = props.getBucket();


        boolean exists = s3Client.listBuckets().buckets().stream()
                .anyMatch(b -> b.name().equals(bucket));


        if (!exists) {
            s3Client.createBucket(CreateBucketRequest.builder().bucket(bucket).build());
        }
    }
}
