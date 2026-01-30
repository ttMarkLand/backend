package com.example.demo.base.config.S3;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class S3HealthRunnerConfig {

    private final S3HealthService s3HealthService;

    @Bean
    public ApplicationRunner s3HealthRunner() {
        return args -> {
            s3HealthService.checkBucket();
            s3HealthService.checkCredentialsAndLog();
        };
    }
}
