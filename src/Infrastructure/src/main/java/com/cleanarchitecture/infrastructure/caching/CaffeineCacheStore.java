package com.cleanarchitecture.infrastructure.caching;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.cleanarchitecture.application.abstractions.caching.CacheStore;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

@Component
class CaffeineCacheStore implements CacheStore {

    private final Cache<String, Object> cache = Caffeine.newBuilder()
        .expireAfterWrite(Duration.ofMinutes(5))
        .maximumSize(10_000)
        .build();

    @Override
    public <T> Optional<T> get(String key, Class<T> type) {
        return Optional.ofNullable(cache.getIfPresent(key)).map(type::cast);
    }

    @Override
    public void put(String key, Object value) {
        cache.put(key, value);
    }

    @Override
    public void evict(String key) {
        cache.invalidate(key);
    }
}
