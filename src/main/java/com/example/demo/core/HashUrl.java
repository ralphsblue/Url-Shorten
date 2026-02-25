package com.example.demo.core;

import com.example.demo.redis.RedisCore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class HashUrl {

    private final RedisCore redisCore;
    private static final String base62 = "q7A9mF0ZxE2HcR4dKJbLwUO1P5N8S6YtMIVaB3gWkQeTnDufhCpiXrjolsvyzG";

    public List<String> generateHash(){
        Long id = redisCore.getNextId();
        log.debug("Generating hash for ID: {}", id);

        StringBuilder sb = new StringBuilder();
        long tempId = id;
        while (tempId > 0){
            long index = tempId % 62;
            sb.append(base62.charAt((int) index));
            tempId /= 62;
        }

        String hash = sb.reverse().toString();
        log.info("Generated hash: {} for ID: {}", hash, id);
        return List.of(hash, id.toString());
    }
}
