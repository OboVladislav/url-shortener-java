package com.urlshortener.service;

import com.urlshortener.model.ShortUrl;
import com.urlshortener.model.User;
import com.urlshortener.repository.UrlRepository;
import com.urlshortener.config.AppConfig;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class UrlShortenerService {
    private final UrlRepository urlRepository;
    private final AppConfig config;
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final int CODE_LENGTH = 6;

    public UrlShortenerService(UrlRepository urlRepository, AppConfig config) {
        this.urlRepository = urlRepository;
        this.config = config;
    }

    public String generateShortCode() {
        String code;
        do {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < CODE_LENGTH; i++) {
                int index = (int) (Math.random() * CHARACTERS.length());
                sb.append(CHARACTERS.charAt(index));
            }
            code = sb.toString();
        } while (urlRepository.exists(code));
        return code;
    }

    public ShortUrl createShortUrl(String originalUrl, UUID userId) {
        String shortCode = generateShortCode();
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(config.getDefaultTtlHours());
        int clickLimit = config.getDefaultClickLimit();

        ShortUrl shortUrl = new ShortUrl(shortCode, originalUrl, userId, clickLimit, expiresAt);
        urlRepository.save(shortUrl);
        return shortUrl;
    }

    public Optional<ShortUrl> accessShortUrl(String shortCode) {
        Optional<ShortUrl> optionalUrl = urlRepository.findByCode(shortCode);
        if (optionalUrl.isPresent()) {
            ShortUrl url = optionalUrl.get();

            if (url.isExpired()) {
                url.deactivate();
                return Optional.empty();
            }

            if (!url.canBeAccessed()) {
                return Optional.empty();
            }

            url.incrementClickCount();
            return Optional.of(url);
        }
        return Optional.empty();
    }

    public List<ShortUrl> getUserUrls(UUID userId) {
        return urlRepository.findByUserId(userId);
    }

    public boolean updateClickLimit(String shortCode, UUID userId, int newLimit) {
        Optional<ShortUrl> optionalUrl = urlRepository.findByCode(shortCode);
        if (optionalUrl.isPresent() && optionalUrl.get().getUserId().equals(userId)) {
            ShortUrl url = optionalUrl.get();
            url.setClickLimit(newLimit);
            return true;
        }
        return false;
    }

    public boolean deleteUrl(String shortCode, UUID userId) {
        return urlRepository.delete(shortCode, userId);
    }

    public void cleanupExpiredUrls() {
        urlRepository.cleanupExpired();
    }

    public Optional<ShortUrl> getUrlInfo(String shortCode, UUID userId) {
        Optional<ShortUrl> optionalUrl = urlRepository.findByCode(shortCode);
        if (optionalUrl.isPresent() && optionalUrl.get().getUserId().equals(userId)) {
            return optionalUrl;
        }
        return Optional.empty();
    }
}