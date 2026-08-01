package com.linkforge.url.cache;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class UrlCacheService {

    private static final String KEY_PREFIX = "linkforge:url:";
    private static final Duration DEFAULT_TTL = Duration.ofHours(1);

    private final StringRedisTemplate redisTemplate;

    public UrlCacheService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public String get(String shortCode) {
        return redisTemplate.opsForValue()
                .get(KEY_PREFIX + shortCode);
    }

    public void put(String shortCode, String originalUrl) {
        put(shortCode, originalUrl, DEFAULT_TTL);
    }

    public void put(
            String shortCode,
            String originalUrl,
            Duration ttl) {

        redisTemplate.opsForValue()
                .set(
                        KEY_PREFIX + shortCode,
                        originalUrl,
                        ttl
                );
    }
    
    public void delete(String shortCode) {
    String key = "linkforge:url:" + shortCode;
    redisTemplate.delete(key);
    }
}