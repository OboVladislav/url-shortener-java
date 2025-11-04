package com.urlshortener.repository;

import com.urlshortener.model.ShortUrl;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class UrlRepository {
    private final Map<String, ShortUrl> urlByCode = new ConcurrentHashMap<>();
    private final Map<UUID, Set<String>> codesByUser = new ConcurrentHashMap<>();

    public void save(ShortUrl shortUrl) {
        urlByCode.put(shortUrl.getShortCode(), shortUrl);
        codesByUser.computeIfAbsent(shortUrl.getUserId(), k -> new HashSet<>())
                .add(shortUrl.getShortCode());
    }

    public Optional<ShortUrl> findByCode(String shortCode) {
        return Optional.ofNullable(urlByCode.get(shortCode));
    }

    public List<ShortUrl> findByUserId(UUID userId) {
        Set<String> userCodes = codesByUser.getOrDefault(userId, Collections.emptySet());
        List<ShortUrl> result = new ArrayList<>();
        for (String code : userCodes) {
            ShortUrl url = urlByCode.get(code);
            if (url != null) {
                result.add(url);
            }
        }
        return result;
    }

    public boolean delete(String shortCode, UUID userId) {
        ShortUrl url = urlByCode.get(shortCode);
        if (url != null && url.getUserId().equals(userId)) {
            urlByCode.remove(shortCode);
            Set<String> userCodes = codesByUser.get(userId);
            if (userCodes != null) {
                userCodes.remove(shortCode);
            }
            return true;
        }
        return false;
    }

    public void cleanupExpired() {
        Iterator<Map.Entry<String, ShortUrl>> iterator = urlByCode.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, ShortUrl> entry = iterator.next();
            if (entry.getValue().isExpired()) {
                UUID userId = entry.getValue().getUserId();
                Set<String> userCodes = codesByUser.get(userId);
                if (userCodes != null) {
                    userCodes.remove(entry.getKey());
                }
                iterator.remove();
            }
        }
    }

    public boolean exists(String shortCode) {
        return urlByCode.containsKey(shortCode);
    }
}