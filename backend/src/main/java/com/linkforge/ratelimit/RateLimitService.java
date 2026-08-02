package com.linkforge.ratelimit;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class RateLimitService {

    private static final int MAX_REQUESTS = 10;
    private static final Duration WINDOW = Duration.ofMinutes(1);

    private static final String KEY_PREFIX = "linkforge:rate:create:";

    private final StringRedisTemplate redisTemplate;

    public RateLimitService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean isAllowed(String clientIp) {

        String key = KEY_PREFIX + clientIp;

        Long requestCount = redisTemplate
                .opsForValue()
                .increment(key);

        if (requestCount != null && requestCount == 1) {
            redisTemplate.expire(key, WINDOW);
        }

        return requestCount != null && requestCount <= MAX_REQUESTS;
    }
}