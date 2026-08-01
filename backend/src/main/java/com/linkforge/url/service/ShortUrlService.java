package com.linkforge.url.service;

import com.linkforge.url.dto.CreateShortUrlRequest;
import com.linkforge.url.dto.ShortUrlResponse;
import com.linkforge.url.entity.ShortUrl;
import com.linkforge.url.repository.ShortUrlRepository;
import com.linkforge.url.util.ShortCodeGenerator;
import org.springframework.stereotype.Service;

import com.linkforge.exception.ShortUrlDisabledException;
import com.linkforge.exception.ShortUrlExpiredException;
import com.linkforge.exception.ShortUrlNotFoundException;

import java.time.LocalDateTime;

@Service
public class ShortUrlService {

    private final ShortUrlRepository repository;
    private final ShortCodeGenerator shortCodeGenerator;

    public ShortUrlService(
            ShortUrlRepository repository,
            ShortCodeGenerator shortCodeGenerator
    ) {
        this.repository = repository;
        this.shortCodeGenerator = shortCodeGenerator;
    }

    public ShortUrlResponse createShortUrl(CreateShortUrlRequest request) {

        String shortCode = generateUniqueShortCode();

        ShortUrl shortUrl = new ShortUrl();

        shortUrl.setOriginalUrl(request.url());
        shortUrl.setShortCode(shortCode);

        ShortUrl savedUrl = repository.save(shortUrl);

        return new ShortUrlResponse(
                savedUrl.getId(),
                savedUrl.getOriginalUrl(),
                savedUrl.getShortCode(),
                "http://localhost:8080/" + savedUrl.getShortCode(),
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

    ShortUrl shortUrl = repository.findByShortCode(shortCode)
            .orElseThrow(() ->
                    new ShortUrlNotFoundException(shortCode)
            );

    if (shortUrl.isDisabled()) {
        throw new ShortUrlDisabledException(shortCode);
    }

    if (shortUrl.getExpiresAt() != null &&
            shortUrl.getExpiresAt().isBefore(LocalDateTime.now())) {

        throw new ShortUrlExpiredException(shortCode);
    }

    return shortUrl.getOriginalUrl();
}
}