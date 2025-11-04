package com.urlshortener.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class ShortUrl {
    private final String shortCode;
    private final String originalUrl;
    private final UUID userId;
    private final LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private int clickLimit;
    private int clickCount;
    private boolean active;

    public ShortUrl(String shortCode, String originalUrl, UUID userId,
                    int clickLimit, LocalDateTime expiresAt) {
        this.shortCode = shortCode;
        this.originalUrl = originalUrl;
        this.userId = userId;
        this.clickLimit = clickLimit;
        this.clickCount = 0;
        this.createdAt = LocalDateTime.now();
        this.expiresAt = expiresAt;
        this.active = true;
    }

    // Getters and setters
    public String getShortCode() { return shortCode; }
    public String getOriginalUrl() { return originalUrl; }
    public UUID getUserId() { return userId; }
    public int getClickLimit() { return clickLimit; }
    public int getClickCount() { return clickCount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public boolean isActive() { return active; }

    public void incrementClickCount() {
        this.clickCount++;
        if (this.clickCount >= this.clickLimit) {
            this.active = false;
        }
    }

    public void setClickLimit(int clickLimit) {
        this.clickLimit = clickLimit;
        // Reactivate if new limit is higher than current count
        if (this.clickCount < clickLimit) {
            this.active = true;
        }
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public void deactivate() {
        this.active = false;
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }

    public boolean canBeAccessed() {
        return active && !isExpired() && clickCount < clickLimit;
    }
}