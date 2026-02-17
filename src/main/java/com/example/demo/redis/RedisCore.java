package com.example.demo.redis;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RedisCore {
    private final StringRedisTemplate redisTemplate;

    private static final String KEY = "url_shortener:next_id";
    private static final String INITIAL_VALUE = "1000_000_000_000";

    @PostConstruct
    public void init(){
        Boolean isCreated = redisTemplate.opsForValue().setIfAbsent(KEY, INITIAL_VALUE);
        if (isCreated){
            System.out.println("Created key: " + KEY);
        } else {
            System.out.println("Key already exists: " + KEY);
        }
    }

    public String getNextId(){
        return redisTemplate.opsForValue().increment(KEY).toString();
    }

    public String getCurrentId(){
        return redisTemplate.opsForValue().get(KEY);
    }
}
