package com.example.demo.core;

import com.example.demo.redis.RedisCore;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HashUrl {

    private final RedisCore redisCore;
    private static final String base62 = "q7A9mF0ZxE2HcR4dKJbLwUO1P5N8S6YtMIVaB3gWkQeTnDufhCpiXrjolsvyzG";

    public List<String> generateHash(){
        Integer id = Integer.valueOf(redisCore.getNextId());
        StringBuilder sb = new StringBuilder();
        while (id > 0){
            int index = id % 62;
            sb.append(base62.charAt(index));
            id /= 62;
        }
        return List.of(sb.reverse().toString(), redisCore.getCurrentId());
    }
}
