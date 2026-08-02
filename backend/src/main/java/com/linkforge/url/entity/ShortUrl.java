package com.linkforge.url.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "short_urls",
        indexes = {
                @Index(
                        name = "idx_short_url_code",
                        columnList = "short_code",
                        unique = true
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class ShortUrl {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            name = "short_code",
            nullable = false,
            unique = true,
            length = 20
    )
    private String shortCode;

    @Column(
            name = "original_url",
            nullable = false,
            length = 2048
    )
    private String originalUrl;

    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private LocalDateTime createdAt;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(
            name = "is_disabled",
            nullable = false
    )
    private boolean disabled = false;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }


}