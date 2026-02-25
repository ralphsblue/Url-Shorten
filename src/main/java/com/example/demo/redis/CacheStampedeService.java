
package com.example.demo.redis;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
public class CacheStampedeService {
    private static final long LOCK_TIMEOUT_SECONDS = 10;
    private static final String LOCK_KEY = "lock:";
    private static final Integer MAX_RETRIES = 100;
    private static final Integer WAIT_TIME_BETWEEN_RETRIES = 50;
    private final StringRedisTemplate redisTemplate;

    public String getUrlString(String hash, Supplier<String> supplier, Duration cacheDuration){
        String cachedValue = getCachedValue(hash);
        if (cachedValue != null){
            System.out.println("Cache hit: " + hash);
            return cachedValue;
        }

        String lockStr = LOCK_KEY + hash;
        if(tryToGetLock(lockStr)){
            try {
                cachedValue = getCachedValue(hash);
                if (cachedValue != null) {
                    System.out.println("Cache hit after acquiring lock: " + hash);
                    return cachedValue;
                }

                String freshValue = supplier.get();
                redisTemplate.opsForValue().set(hash, freshValue, cacheDuration);
                return freshValue;
            }
            finally {
                releaseLock(lockStr);
            }
        }
        else {
            return waitForLockOrFallback(hash, supplier, cacheDuration);
        }
    }

    private String getCachedValue(String hash){
        return redisTemplate.opsForValue().get(hash);
    }

    private boolean tryToGetLock(String lockStr){
        Boolean acquired = redisTemplate.opsForValue()
                .setIfAbsent(lockStr, "locked", LOCK_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        return Boolean.TRUE.equals(acquired);
    }

    private void releaseLock(String lockStr){
        redisTemplate.delete(lockStr);
    }

    private String waitForLockOrFallback(String hash, Supplier<String> supplier, Duration cacheDuration){
        for (int i = 0; i < MAX_RETRIES; i++) {
            try {
                Thread.sleep(WAIT_TIME_BETWEEN_RETRIES);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
            String cachedValue = getCachedValue(hash);
            if (cachedValue != null) {
                return cachedValue;
            }
        }

        String value = supplier.get();
        if (value != null){
            redisTemplate.opsForValue().set(hash, value, cacheDuration);
        }
        return value;
    }
}
