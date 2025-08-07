package com.spring.batch.producer_batch.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Date;

@Data
@Configuration
@ConfigurationProperties("producer-batch")
public class BatchProperties {

    private Date backDate;

    private Integer chunkSize;

    private S3Bucket s3Bucket;

    @ConfigurationProperties(prefix = "producer-batch.s3Bucket")
    @Data
    public static class S3Bucket{
        private String s3BucketName;
        private String s3PrefixPath;
        private String s3SubPath;
    }
}
