package com.urlshortener.repository;

import com.urlshortener.model.ShortUrl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class UrlRepositoryTest {
    private UrlRepository urlRepository;
    private UUID testUserId;
    private ShortUrl testShortUrl;

    @BeforeEach
    void setUp() {
        urlRepository = new UrlRepository();
        testUserId = UUID.randomUUID();

        // Создаем тестовую ссылку
        testShortUrl = new ShortUrl(
                "test123",
                "https://example.com",
                testUserId,
                100,
                LocalDateTime.now().plusHours(24)
        );
    }

    @Test
    void testSaveAndFindByCode() {
        // When
        urlRepository.save(testShortUrl);
        Optional<ShortUrl> found = urlRepository.findByCode("test123");

        // Then
        assertTrue(found.isPresent());
        assertEquals(testShortUrl.getShortCode(), found.get().getShortCode());
        assertEquals(testShortUrl.getOriginalUrl(), found.get().getOriginalUrl());
        assertEquals(testUserId, found.get().getUserId());
    }

    @Test
    void testFindByCode_NotFound() {
        // When
        Optional<ShortUrl> found = urlRepository.findByCode("nonexistent");

        // Then
        assertFalse(found.isPresent());
    }

    @Test
    void testFindByUserId() {
        // Given
        urlRepository.save(testShortUrl);

        // Create another URL for same user
        ShortUrl anotherUrl = new ShortUrl(
                "test456",
                "https://google.com",
                testUserId,
                50,
                LocalDateTime.now().plusHours(12)
        );
        urlRepository.save(anotherUrl);

        // When
        List<ShortUrl> userUrls = urlRepository.findByUserId(testUserId);

        // Then
        assertEquals(2, userUrls.size());
        assertTrue(userUrls.stream().anyMatch(url -> url.getShortCode().equals("test123")));
        assertTrue(userUrls.stream().anyMatch(url -> url.getShortCode().equals("test456")));
    }

    @Test
    void testFindByUserId_NoUrls() {
        // When
        List<ShortUrl> userUrls = urlRepository.findByUserId(UUID.randomUUID());

        // Then
        assertTrue(userUrls.isEmpty());
    }

    @Test
    void testDelete_Success() {
        // Given
        urlRepository.save(testShortUrl);

        // When
        boolean result = urlRepository.delete("test123", testUserId);

        // Then
        assertTrue(result);
        assertFalse(urlRepository.findByCode("test123").isPresent());
    }

    @Test
    void testDelete_WrongUser() {
        // Given
        urlRepository.save(testShortUrl);
        UUID wrongUserId = UUID.randomUUID();

        // When
        boolean result = urlRepository.delete("test123", wrongUserId);

        // Then
        assertFalse(result);
        assertTrue(urlRepository.findByCode("test123").isPresent());
    }

    @Test
    void testDelete_NotFound() {
        // When
        boolean result = urlRepository.delete("nonexistent", testUserId);

        // Then
        assertFalse(result);
    }

    @Test
    void testExists() {
        // Given
        urlRepository.save(testShortUrl);

        // When & Then
        assertTrue(urlRepository.exists("test123"));
        assertFalse(urlRepository.exists("nonexistent"));
    }

    @Test
    void testCleanupExpired() {
        // Given - создаем просроченную ссылку
        ShortUrl expiredUrl = new ShortUrl(
                "expired",
                "https://expired.com",
                testUserId,
                10,
                LocalDateTime.now().minusHours(1) // уже истекла
        );
        urlRepository.save(expiredUrl);

        // When
        urlRepository.cleanupExpired();

        // Then
        assertFalse(urlRepository.exists("expired"));
    }

    @Test
    void testMultipleUsersSameUrl() {
        // Given
        UUID user1 = UUID.randomUUID();
        UUID user2 = UUID.randomUUID();

        ShortUrl url1 = new ShortUrl("abc123", "https://same.com", user1, 10, LocalDateTime.now().plusHours(24));
        ShortUrl url2 = new ShortUrl("def456", "https://same.com", user2, 10, LocalDateTime.now().plusHours(24));

        // When
        urlRepository.save(url1);
        urlRepository.save(url2);

        // Then
        assertEquals(1, urlRepository.findByUserId(user1).size());
        assertEquals(1, urlRepository.findByUserId(user2).size());
        assertTrue(urlRepository.exists("abc123"));
        assertTrue(urlRepository.exists("def456"));
    }
}