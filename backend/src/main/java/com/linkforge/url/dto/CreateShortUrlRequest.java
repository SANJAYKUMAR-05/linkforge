package com.linkforge.url.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDateTime;

public record CreateShortUrlRequest(

        @NotBlank(message = "URL must not be blank")
        @Pattern(
                regexp = "^https?://.*$",
                message = "URL must start with http:// or https://"
        )
        String url,

        LocalDateTime expiresAt

) {
}