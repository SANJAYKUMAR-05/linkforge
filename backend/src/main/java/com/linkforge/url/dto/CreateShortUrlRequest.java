package com.linkforge.url.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateShortUrlRequest(

        @NotBlank(message = "URL cannot be empty")
        String url

) {
}