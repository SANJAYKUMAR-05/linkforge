package com.linkforge.url.controller;

import com.linkforge.exception.RateLimitExceededException;
import com.linkforge.ratelimit.RateLimitService;
import com.linkforge.url.dto.CreateShortUrlRequest;
import com.linkforge.url.dto.ShortUrlResponse;
import com.linkforge.url.dto.UrlStatsResponse;
import com.linkforge.url.service.ShortUrlService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/urls")
public class ShortUrlController {

    private final ShortUrlService shortUrlService;
    private final RateLimitService rateLimitService;

    public ShortUrlController(
            ShortUrlService shortUrlService,
            RateLimitService rateLimitService) {

        this.shortUrlService = shortUrlService;
        this.rateLimitService = rateLimitService;
    }

    // =========================================================
    // CREATE SHORT URL
    // =========================================================
    @PostMapping
    public ResponseEntity<ShortUrlResponse> createShortUrl(
            @Valid @RequestBody CreateShortUrlRequest request,
            HttpServletRequest httpRequest) {

        // Get real client IP behind Render reverse proxy
        String forwardedFor =
                httpRequest.getHeader("X-Forwarded-For");

        String clientIp;

        if (forwardedFor != null && !forwardedFor.isBlank()) {

            // X-Forwarded-For:
            // clientIP, proxy1, proxy2...
            clientIp = forwardedFor
                    .split(",")[0]
                    .trim();

        } else {

            clientIp = httpRequest.getRemoteAddr();
        }

        System.out.println(
                "RATE LIMIT CLIENT IP: " + clientIp
        );

        // Redis-backed rate limiting
        if (!rateLimitService.isAllowed(clientIp)) {
            throw new RateLimitExceededException();
        }

        ShortUrlResponse response =
                shortUrlService.createShortUrl(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    // =========================================================
    // DISABLE SHORT URL
    // =========================================================
    @PatchMapping("/{shortCode}/disable")
    public ResponseEntity<Void> disableShortUrl(
            @PathVariable String shortCode) {

        shortUrlService.disableShortUrl(shortCode);

        return ResponseEntity
                .noContent()
                .build();
    }


    // =========================================================
    // GET URL STATISTICS
    // =========================================================
    @GetMapping("/{shortCode}/stats")
    public ResponseEntity<UrlStatsResponse> getUrlStats(
            @PathVariable String shortCode) {

        UrlStatsResponse response =
                shortUrlService.getUrlStats(shortCode);

        return ResponseEntity.ok(response);
    }


    // =========================================================
    // BENCHMARK ONLY - DELETE URL FROM REDIS CACHE
    // =========================================================
    @DeleteMapping("/{shortCode}/cache")
    public ResponseEntity<Void> evictCache(
            @PathVariable String shortCode) {

        shortUrlService.evictCache(shortCode);

        System.out.println(
                "CACHE EVICTION REQUEST: " + shortCode
        );

        return ResponseEntity
                .noContent()
                .build();
    }
}