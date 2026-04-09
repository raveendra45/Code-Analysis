package com.inspector.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Configuration
public class RateLimitConfig {

    @Value("${app.rate-limit.api-rpm}")
    private int apiRpm;

    @Value("${app.rate-limit.upload-rpm}")
    private int uploadRpm;

    private final Map<String, Bucket> apiBuckets = new ConcurrentHashMap<>();
    private final Map<String, Bucket> uploadBuckets = new ConcurrentHashMap<>();

    /**
     * Resolves an API bucket for a specific consumer (IP or User ID).
     */
    public Bucket resolveApiBucket(String key) {
        return apiBuckets.computeIfAbsent(key, k -> createBucket(apiRpm));
    }

    /**
     * Resolves an Upload bucket for a specific consumer (IP or User ID).
     */
    public Bucket resolveUploadBucket(String key) {
        return uploadBuckets.computeIfAbsent(key, k -> createBucket(uploadRpm));
    }

    private Bucket createBucket(int rpm) {
        Bandwidth limit = Bandwidth.classic(rpm, Refill.intervally(rpm, Duration.ofMinutes(1)));
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }
}
