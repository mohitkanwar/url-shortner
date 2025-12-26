package com.mohitkanwar.open.urlshortener.url_redirection_service.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@Slf4j
public class UrlCacheService {
    @Autowired
    private final ReactiveStringRedisTemplate redisTemplate;

    public UrlCacheService(ReactiveStringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public Mono<String> getLongUrl(String shortCode) {

            return redisTemplate.opsForValue().get("URL:" + shortCode)
                    .doOnError(e -> log.error("Redis GET error: {}", e.getMessage(), e))
                    .onErrorResume(e -> Mono.empty());


    }

    public Mono<Boolean> cacheUrl(String shortCode, String longUrl) {
            return redisTemplate.opsForValue()
                    .set("URL:" + shortCode, longUrl, java.time.Duration.ofMinutes(5))
                    .doOnError(e -> log.error("Redis GET error: {}", e.getMessage(), e))
                    .onErrorResume(e -> Mono.empty());

    }
}
