package com.linkforge.url.controller;

import com.linkforge.url.dto.CreateShortUrlRequest;
import com.linkforge.url.dto.ShortUrlResponse;
import com.linkforge.url.service.ShortUrlService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/urls")
public class ShortUrlController {

    private final ShortUrlService shortUrlService;

    public ShortUrlController(ShortUrlService shortUrlService) {
        this.shortUrlService = shortUrlService;
    }

    @PostMapping
    public ResponseEntity<ShortUrlResponse> createShortUrl(
            @Valid @RequestBody CreateShortUrlRequest request
    ) {

        ShortUrlResponse response =
                shortUrlService.createShortUrl(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PatchMapping("/{shortCode}/disable")
    public ResponseEntity<Void> disableShortUrl(
        @PathVariable String shortCode) {

    shortUrlService.disableShortUrl(shortCode);

    return ResponseEntity.noContent().build();
    }
}