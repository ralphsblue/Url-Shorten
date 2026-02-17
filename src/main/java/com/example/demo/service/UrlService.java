package com.example.demo.service;

import com.example.demo.core.HashUrl;
import com.example.demo.dto.UrlRequestDTO;
import com.example.demo.dto.UrlResposeDTO;
import com.example.demo.entity.Url;
import com.example.demo.mapper.UrlMapper;
import com.example.demo.repository.UrlRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class UrlService {

    private final UrlMapper urlMapper;
    private final UrlRepository urlRepository;
    private final HashUrl hashUrl;
    private final StringRedisTemplate redisTemplate;
    private static final long EXPIRATION_TIME = 60L;

    public UrlResposeDTO saveUrl(UrlRequestDTO url){
        List<String> hashCore = hashUrl.generateHash();

        Url NewUrl = Url.builder()
                .id(Integer.valueOf(hashCore.get(1)))
                .hash(hashCore.get(0))
                .url(url.getUrl())
                .build();

        return urlMapper.urlToUrlDTO(urlRepository.save(NewUrl));
    }

    public String getUrlFromHash(String hash){
        String isCached = redisTemplate.opsForValue().get(hash);
        if (isCached != null){
            System.out.println("cached value");
            return isCached;
        }

        Url newUrl = urlRepository.findByHash(hash).orElseThrow(
                () -> new RuntimeException("Url not found")
        );
        redisTemplate.opsForValue().set(hash, newUrl.getUrl(), EXPIRATION_TIME, TimeUnit.MINUTES);
        return newUrl.getUrl();
    }
}
