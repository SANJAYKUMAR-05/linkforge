package com.linkforge.url.service;

import com.linkforge.exception.ShortUrlDisabledException;
import com.linkforge.exception.ShortUrlExpiredException;
import com.linkforge.exception.ShortUrlNotFoundException;
import com.linkforge.url.cache.UrlCacheService;
import com.linkforge.url.dto.CreateShortUrlRequest;
import com.linkforge.url.dto.ShortUrlResponse;
import com.linkforge.url.entity.ShortUrl;
import com.linkforge.url.repository.ShortUrlRepository;
import com.linkforge.url.dto.UrlStatsResponse;
import com.linkforge.url.util.ShortCodeGenerator;
import com.linkforge.url.analytics.UrlAnalyticsService;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Value;

@Service
public class ShortUrlService {

    private final ShortUrlRepository repository;
    private final ShortCodeGenerator shortCodeGenerator;
    private final UrlCacheService cacheService;
    private final UrlAnalyticsService analyticsService;
    private final String baseUrl;

    public ShortUrlService(
        ShortUrlRepository repository,
        ShortCodeGenerator shortCodeGenerator,
        UrlCacheService cacheService,
        UrlAnalyticsService analyticsService,
        @Value("${app.base-url}") String baseUrl) {

    this.repository = repository;
    this.shortCodeGenerator = shortCodeGenerator;
    this.cacheService = cacheService;
    this.analyticsService = analyticsService;
    this.baseUrl = baseUrl;
}

    public ShortUrlResponse createShortUrl(CreateShortUrlRequest request) {

        String shortCode = generateUniqueShortCode();

        ShortUrl shortUrl = new ShortUrl();

        shortUrl.setOriginalUrl(request.url());
        shortUrl.setShortCode(shortCode);

        // Save expiration time if provided
        shortUrl.setExpiresAt(request.expiresAt());

        ShortUrl savedUrl = repository.save(shortUrl);

        return new ShortUrlResponse(
                savedUrl.getId(),
                savedUrl.getOriginalUrl(),
                savedUrl.getShortCode(),
                baseUrl + "/" + savedUrl.getShortCode(),
                savedUrl.getCreatedAt(),
                savedUrl.getExpiresAt()
        );
    }

    private String generateUniqueShortCode() {

        String shortCode;

        do {
            shortCode = shortCodeGenerator.generate();
        } while (repository.existsByShortCode(shortCode));

        return shortCode;
    }

    public String getOriginalUrl(String shortCode) {

        // 1. Check Redis first
    String cachedUrl = cacheService.get(shortCode);

    if (cachedUrl != null) {

    System.out.println("CACHE HIT: " + shortCode);

    analyticsService.recordClick(shortCode);

    return cachedUrl;
    }

        System.out.println("CACHE MISS: " + shortCode);

        // 2. Redis miss -> query MySQL
        ShortUrl shortUrl = repository.findByShortCode(shortCode)
                .orElseThrow(() ->
                        new ShortUrlNotFoundException(shortCode)
                );

        // 3. Check disabled state
        if (shortUrl.isDisabled()) {
            throw new ShortUrlDisabledException(shortCode);
        }

        // 4. Check expiration
        if (shortUrl.getExpiresAt() != null &&
                shortUrl.getExpiresAt().isBefore(LocalDateTime.now())) {

            throw new ShortUrlExpiredException(shortCode);
        }

        // 5. Default Redis cache TTL = 1 hour
        Duration cacheTtl = Duration.ofHours(1);

        /*
         * If the URL itself expires before 1 hour,
         * Redis must expire the cached value earlier too.
         */
        if (shortUrl.getExpiresAt() != null) {

            Duration untilExpiration =
                    Duration.between(
                            LocalDateTime.now(),
                            shortUrl.getExpiresAt()
                    );

            if (untilExpiration.compareTo(cacheTtl) < 0) {
                cacheTtl = untilExpiration;
            }
        }

        // 6. Store successful lookup in Redis
        cacheService.put(
                shortCode,
                shortUrl.getOriginalUrl(),
                cacheTtl
        );
        analyticsService.recordClick(shortCode);
        return shortUrl.getOriginalUrl();
    }

    public void disableShortUrl(String shortCode) {

    ShortUrl shortUrl = repository.findByShortCode(shortCode)
            .orElseThrow(() ->
                    new ShortUrlNotFoundException(shortCode)
            );

    shortUrl.setDisabled(true);

    repository.save(shortUrl);

    cacheService.delete(shortCode);

    System.out.println("CACHE INVALIDATED: " + shortCode);
    }

    public UrlStatsResponse getUrlStats(String shortCode) {

    ShortUrl shortUrl = repository.findByShortCode(shortCode)
            .orElseThrow(() ->
                    new ShortUrlNotFoundException(shortCode)
            );

    long clickCount =
            analyticsService.getClickCount(shortCode);

    return new UrlStatsResponse(
            shortUrl.getShortCode(),
            shortUrl.getOriginalUrl(),
            clickCount,
            shortUrl.getCreatedAt(),
            shortUrl.getExpiresAt(),
            shortUrl.isDisabled()
    );
}

public void evictCache(String shortCode) {

    cacheService.delete(shortCode);

    System.out.println(
            "CACHE EVICTED FOR BENCHMARK: " + shortCode
    );
}

}