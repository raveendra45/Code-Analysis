package com.inspector.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

@Configuration
public class S3Config {

    @Value("${app.aws.region}")
    private String region;

    @Value("${app.aws.access-key}")
    private String accessKey;

    @Value("${app.aws.secret-key}")
    private String secretKey;

    @Bean
    public S3Client s3Client() {
        if (accessKey == null || accessKey.trim().isEmpty() ||
                secretKey == null || secretKey.trim().isEmpty()) {
            System.out.println("⚠️  AWS credentials not provided. Using dummy S3Client for local development.");
            // Return a dummy that will throw a clear error only when actually used
            return new DummyS3Client();
        }

        return S3Client.builder()
                .region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKey, secretKey)
                ))
                .build();
    }

    @Bean
    public S3Presigner s3Presigner() {
        if (accessKey == null || accessKey.trim().isEmpty() ||
                secretKey == null || secretKey.trim().isEmpty()) {
            System.out.println("⚠️  AWS credentials not provided. S3 Presigner disabled for local development.");
            return null;
        }

        return S3Presigner.builder()
                .region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKey, secretKey)
                ))
                .build();
    }
}

// Simple dummy implementation - add this inside the same file
class DummyS3Client implements software.amazon.awssdk.services.s3.S3Client {
    @Override
    public String serviceName() {
        return "dummy-s3";
    }

    @Override
    public void close() {
        // do nothing
    }
}