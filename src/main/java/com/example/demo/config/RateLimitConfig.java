package com.example.demo.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.BucketConfiguration;
import io.github.bucket4j.Refill;
import io.github.bucket4j.distributed.ExpirationAfterWriteStrategy;
import io.github.bucket4j.distributed.proxy.ProxyManager;
import io.github.bucket4j.redis.lettuce.cas.LettuceBasedProxyManager;
import io.lettuce.core.api.StatefulRedisConnection;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RequiredArgsConstructor
@Component
@Slf4j
public class RateLimitConfig {

    private final Map<String, Bucket> cache = new ConcurrentHashMap<>();
    private static final int CAPACITY = 10;
    private static final Duration REFILL_DURATION = Duration.ofMinutes(1);
    private final ProxyManager<byte[]> proxyManager;

    public Bucket resolveBucket(String key) {
        return proxyManager.builder()
                .build(key.getBytes(), () -> BucketConfiguration.builder()
                        .addLimit(Bandwidth.classic(10, Refill.greedy(10, Duration.ofMinutes(1))))
                        .build());
    }

//    public Bucket resolveBucket(String key) {
//        return cache.computeIfAbsent(key, k -> {
//            log.info("Creating new rate limit bucket for key: {}", k);
//            return createNewBucket();
//        });
//    }

    private Bucket createNewBucket() {
        Refill refill = Refill.greedy(CAPACITY, REFILL_DURATION);
        Bandwidth limit = Bandwidth.classic(CAPACITY, refill);
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }
}
