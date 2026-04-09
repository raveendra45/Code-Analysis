package com.inspector.service.storage;

import com.inspector.exception.InspectorException;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.io.InputStream;
import java.time.Duration;

@Slf4j
@Service
@RequiredArgsConstructor
public class S3StorageService {

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;

    @Value("${app.aws.s3.bucket-name}")
    private String bucketName;

    @Value("${app.aws.s3.presigned-url-expiry-minutes:60}")
    private long presignedUrlExpiryMinutes;

    @PostConstruct
    public void validateConfig() {
        if (!StringUtils.hasText(bucketName)) {
            throw new IllegalStateException("AWS S3 Bucket name is NOT configured! Please set 'app.aws.s3.bucket-name' or 'S3_BUCKET_NAME' env var.");
        }
        log.info("S3 Storage Service initialized with bucket: {}", bucketName);
    }

    public void uploadFile(String key, InputStream content, long contentLength, String contentType) {
        log.info("Uploading file to S3: {}/{}", bucketName, key);

        try {
            // Development Local Storage Bypass
            if (Boolean.getBoolean("app.storage.use-local") ||
                    "true".equals(System.getProperty("app.storage.use-local"))) {

                Path uploadDir = Paths.get("uploads");
                Files.createDirectories(uploadDir);
                Path targetPath = uploadDir.resolve(key.replaceAll("[/:]", "_"));

                Files.copy(content, targetPath, StandardCopyOption.REPLACE_EXISTING);
                log.info("✅ File saved LOCALLY: {}", targetPath);
                return;
            }

            // Original AWS Code (unchanged)
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .contentType(contentType)
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(content, contentLength));

        } catch (Exception e) {
            log.error("Failed to upload file to S3", e);
            throw new InspectorException("Could not upload file to storage", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    public InputStream downloadFile(String key) {
        try {
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();

            return s3Client.getObject(getObjectRequest);
        } catch (Exception e) {
            log.error("Failed to download file from S3: {}", key, e);
            throw new InspectorException("Could not retrieve file from storage", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public void deleteFile(String key) {
        try {
            s3Client.deleteObject(builder -> builder.bucket(bucketName).key(key));
        } catch (Exception e) {
            log.warn("Failed to delete file from S3: {}", key, e);
        }
    }

    public String generatePresignedUrl(String key) {
        try {
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();

            GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                    .signatureDuration(Duration.ofMinutes(presignedUrlExpiryMinutes))
                    .getObjectRequest(getObjectRequest)
                    .build();

            return s3Presigner.presignGetObject(presignRequest).url().toString();
        } catch (Exception e) {
            throw new InspectorException("Failed to generate download URL", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
