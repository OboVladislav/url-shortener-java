package com.urlshortener.service;

import com.urlshortener.config.AppConfig;
import com.urlshortener.model.ShortUrl;
import com.urlshortener.repository.UrlRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class UrlShortenerServiceTest {
    private UrlShortenerService urlService;
    private UrlRepository urlRepository;
    private UUID testUserId;

    @BeforeEach
    void setUp() {
        urlRepository = new UrlRepository();
        AppConfig config = new AppConfig();
        urlService = new UrlShortenerService(urlRepository, config);
        testUserId = UUID.randomUUID();
    }

    @Test
    void testCreateShortUrl() {
        // Given
        String originalUrl = "https://example.com";

        // When
        ShortUrl shortUrl = urlService.createShortUrl(originalUrl, testUserId);

        // Then
        assertNotNull(shortUrl);
        assertEquals(originalUrl, shortUrl.getOriginalUrl());
        assertEquals(testUserId, shortUrl.getUserId());
        assertEquals(6, shortUrl.getShortCode().length());
        assertTrue(shortUrl.canBeAccessed());
    }

    @Test
    void testGenerateUniqueCodes() {
        // When
        String code1 = urlService.generateShortCode();
        String code2 = urlService.generateShortCode();

        // Then
        assertNotEquals(code1, code2);
        assertEquals(6, code1.length());
        assertEquals(6, code2.length());
        assertTrue(code1.matches("[A-Za-z0-9]+"));
        assertTrue(code2.matches("[A-Za-z0-9]+"));
    }

    @Test
    void testAccessShortUrl_Success() {
        // Given
        ShortUrl shortUrl = urlService.createShortUrl("https://example.com", testUserId);

        // When
        Optional<ShortUrl> accessed = urlService.accessShortUrl(shortUrl.getShortCode());

        // Then
        assertTrue(accessed.isPresent());
        assertEquals(1, accessed.get().getClickCount());
    }

    @Test
    void testAccessShortUrl_NotFound() {
        // When
        Optional<ShortUrl> accessed = urlService.accessShortUrl("INVALID");

        // Then
        assertFalse(accessed.isPresent());
    }

    @Test
    void testAccessShortUrl_ExceedLimit() {
        // Given - создаем ссылку с лимитом 1 переход
        ShortUrl shortUrl = new ShortUrl(
                "limit1",
                "https://limited.com",
                testUserId,
                1,  // всего 1 переход
                LocalDateTime.now().plusHours(24)
        );
        urlRepository.save(shortUrl);

        // When - первый переход
        Optional<ShortUrl> firstAccess = urlService.accessShortUrl("limit1");

        // Then - должен работать
        assertTrue(firstAccess.isPresent());
        assertEquals(1, firstAccess.get().getClickCount());

        // When - второй переход (превышение лимита)
        Optional<ShortUrl> secondAccess = urlService.accessShortUrl("limit1");

        // Then - должен вернуть empty
        assertFalse(secondAccess.isPresent());
    }

    @Test
    void testUpdateClickLimit_Success() {
        // Given
        ShortUrl shortUrl = urlService.createShortUrl("https://example.com", testUserId);

        // When
        boolean result = urlService.updateClickLimit(shortUrl.getShortCode(), testUserId, 200);

        // Then
        assertTrue(result);
        Optional<ShortUrl> updated = urlRepository.findByCode(shortUrl.getShortCode());
        assertTrue(updated.isPresent());
        assertEquals(200, updated.get().getClickLimit());
    }

    @Test
    void testUpdateClickLimit_WrongUser() {
        // Given
        ShortUrl shortUrl = urlService.createShortUrl("https://example.com", testUserId);
        UUID wrongUser = UUID.randomUUID();

        // When
        boolean result = urlService.updateClickLimit(shortUrl.getShortCode(), wrongUser, 200);

        // Then
        assertFalse(result);
    }

    @Test
    void testDeleteUrl_Success() {
        // Given
        ShortUrl shortUrl = urlService.createShortUrl("https://example.com", testUserId);

        // When
        boolean result = urlService.deleteUrl(shortUrl.getShortCode(), testUserId);

        // Then
        assertTrue(result);
        assertFalse(urlRepository.findByCode(shortUrl.getShortCode()).isPresent());
    }

    @Test
    void testGetUserUrls() {
        // Given
        urlService.createShortUrl("https://example1.com", testUserId);
        urlService.createShortUrl("https://example2.com", testUserId);

        // When
        var userUrls = urlService.getUserUrls(testUserId);

        // Then
        assertEquals(2, userUrls.size());
    }

    @Test
    void testGetUrlInfo_Success() {
        // Given
        ShortUrl shortUrl = urlService.createShortUrl("https://example.com", testUserId);

        // When
        Optional<ShortUrl> info = urlService.getUrlInfo(shortUrl.getShortCode(), testUserId);

        // Then
        assertTrue(info.isPresent());
        assertEquals(shortUrl.getShortCode(), info.get().getShortCode());
    }

    @Test
    void testGetUrlInfo_WrongUser() {
        // Given
        ShortUrl shortUrl = urlService.createShortUrl("https://example.com", testUserId);
        UUID wrongUser = UUID.randomUUID();

        // When
        Optional<ShortUrl> info = urlService.getUrlInfo(shortUrl.getShortCode(), wrongUser);

        // Then
        assertFalse(info.isPresent());
    }
}