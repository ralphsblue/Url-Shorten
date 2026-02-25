package com.example.demo.redis;

import com.example.demo.repository.UrlRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class RedisCore {
    private final StringRedisTemplate redisTemplate;
    private final UrlRepository urlRepository;

    private static final String KEY = "url_shortener:next_id";
    private static final long INITIAL_VALUE_LONG = 100_000_000_000L;

    @PostConstruct
    public void init(){
        try {
            Boolean isCreated = redisTemplate.opsForValue().setIfAbsent(KEY, String.valueOf(INITIAL_VALUE_LONG));
            if (Boolean.TRUE.equals(isCreated)){
                log.info("Created key: {}", KEY);
            } else {
                log.info("Key already exists: {}", KEY);
            }
        } catch (RedisConnectionFailureException e) {
            log.warn("Redis not available during initialization. Will use database fallback for ID generation.");
        }
    }

    public Long getNextId(){
        try {
            Long nextId = redisTemplate.opsForValue().increment(KEY);
            log.debug("Generated ID from Redis: {}", nextId);
            return nextId;
        } catch (RedisConnectionFailureException e) {
            log.warn("Redis unavailable, falling back to database sequence");
            return getFallbackNextId();
        }
    }

    private Long getFallbackNextId() {
        Long maxId = urlRepository.findMaxId();
        long nextId = (maxId != null && maxId >= INITIAL_VALUE_LONG)
            ? maxId + 1
            : INITIAL_VALUE_LONG;
        log.info("Generated fallback ID from database: {}", nextId);
        return nextId;
    }
}
