package com.linkforge.url.analytics;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class UrlAnalyticsService {

    private static final String CLICK_KEY_PREFIX =
            "linkforge:analytics:clicks:";

    private final StringRedisTemplate redisTemplate;

    public UrlAnalyticsService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void recordClick(String shortCode) {

        String key = CLICK_KEY_PREFIX + shortCode;

        redisTemplate
                .opsForValue()
                .increment(key);
    }

    public long getClickCount(String shortCode) {

        String key = CLICK_KEY_PREFIX + shortCode;

        String value = redisTemplate
                .opsForValue()
                .get(key);

        if (value == null) {
            return 0L;
        }

        return Long.parseLong(value);
    }
}