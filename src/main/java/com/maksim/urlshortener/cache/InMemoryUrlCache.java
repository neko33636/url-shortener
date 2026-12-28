package com.maksim.urlshortener.cache;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Profile("test")
public class InMemoryUrlCache implements UrlCache {

    private final Map<String, String> store = new ConcurrentHashMap<>();

    @Override
    public Optional<String> get(String shortCode) {
        return Optional.ofNullable(store.get(shortCode));
    }

    @Override
    public void put(String shortCode, String originalUrl) {
        store.put(shortCode, originalUrl);
    }

    @Override
    public void evict(String shortCode) {
        store.remove(shortCode);
    }
}
