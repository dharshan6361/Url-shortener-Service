package com.dharshan.urlshortener.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** One row in the url_mapping table: short code -> original URL. */
@Entity
@Table(name = "url_mapping")
public class UrlMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 2048)
    private String originalUrl;

    // unique = true makes the DATABASE reject duplicate codes, even if two requests race
    @Column(nullable = false, unique = true, length = 20)
    private String shortCode;

    private LocalDateTime createdAt = LocalDateTime.now();

    private long clickCount = 0;

    protected UrlMapping() { }   // required by JPA

    public UrlMapping(String originalUrl, String shortCode) {
        this.originalUrl = originalUrl;
        this.shortCode = shortCode;
    }

    public Long getId() { return id; }
    public String getOriginalUrl() { return originalUrl; }
    public String getShortCode() { return shortCode; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public long getClickCount() { return clickCount; }
}
