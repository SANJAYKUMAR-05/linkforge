package com.linkforge.url.dto;

import java.time.LocalDateTime;

public record UrlStatsResponse(
        String shortCode,
        String originalUrl,
        long clickCount,
        LocalDateTime createdAt,
        LocalDateTime expiresAt,
        boolean disabled
) {
}