package com.linkforge.url.dto;

import java.time.LocalDateTime;

public record ShortUrlResponse(

        Long id,
        String originalUrl,
        String shortCode,
        String shortUrl,
        LocalDateTime createdAt,
        LocalDateTime expiresAt

) {
}