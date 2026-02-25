package com.example.demo.service;

import com.example.demo.core.HashUrl;
import com.example.demo.dto.UrlRequestDTO;
import com.example.demo.dto.UrlResposeDTO;
import com.example.demo.entity.Url;
import com.example.demo.mapper.UrlMapper;
import com.example.demo.redis.CacheStampedeService;
import com.example.demo.repository.UrlRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UrlService {

    private final UrlMapper urlMapper;
    private final UrlRepository urlRepository;
    private final HashUrl hashUrl;
    private final CacheStampedeService cacheStampedeService;
    
    private static final String CACHE_KEY_PREFIX = "url:";
    private static final Duration CACHE_DURATION = Duration.ofMinutes(60);

    public UrlResposeDTO saveUrl(UrlRequestDTO url){
        List<String> hashCore = hashUrl.generateHash();

        Url newUrl = Url.builder()
                .id(Long.valueOf(hashCore.get(1)))
                .hash(hashCore.get(0))
                .url(url.getUrl())
                .build();

        return urlMapper.urlToUrlDTO(urlRepository.save(newUrl));
    }

    public String getUrlFromHash(String hash){
        String cacheKey = CACHE_KEY_PREFIX + hash;
        String url = cacheStampedeService.getUrlString(cacheKey,
                () -> {
                    Url foundUrl = urlRepository.findByHash(hash).orElseThrow(() -> new RuntimeException("Url not found"));
                    return foundUrl.getUrl();
                },
                CACHE_DURATION
        );

        return url;
    }


}
