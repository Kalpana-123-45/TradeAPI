package com.tradeapi.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class InMemoryCache {

    @Value("${cache.ttl.seconds:3600}")
    private long ttlSeconds;

    private final Map<String, CacheEntry> store = new ConcurrentHashMap<>();

    public void put(String key, Object value) {
        store.put(key, new CacheEntry(value, Instant.now().plusSeconds(ttlSeconds)));
        log.info("Cached key '{}' (TTL={}s)", key, ttlSeconds);
    }

    public Optional<Object> get(String key) {
        CacheEntry entry = store.get(key);
        if (entry == null) return Optional.empty();
        if (Instant.now().isAfter(entry.expiresAt())) {
            store.remove(key);
            log.debug("Cache expired for key: {}", key);
            return Optional.empty();
        }
        log.info("Cache hit for key: {}", key);
        return Optional.of(entry.value());
    }

    public void invalidate(String key) {
        store.remove(key);
    }

    private record CacheEntry(Object value, Instant expiresAt) {}
}
