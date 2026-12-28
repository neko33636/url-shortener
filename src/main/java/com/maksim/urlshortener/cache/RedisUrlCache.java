package com.maksim.urlshortener.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

@Component
@Profile("!test")
public class RedisUrlCache implements UrlCache {

    private static final Logger log = LoggerFactory.getLogger(RedisUrlCache.class);
    private static final String KEY_PREFIX = "url:short:";

    private final StringRedisTemplate redisTemplate;
    private final Duration ttl;

    public RedisUrlCache(StringRedisTemplate redisTemplate,
                         @Value("${app.cache.url-ttl-seconds:3600}") long ttlSeconds) {
        this.redisTemplate = redisTemplate;
        this.ttl = Duration.ofSeconds(ttlSeconds);
    }

    @Override
    public Optional<String> get(String shortCode) {
        try {
            return Optional.ofNullable(redisTemplate.opsForValue().get(KEY_PREFIX + shortCode));
        } catch (Exception ex) {
            log.warn("Redis GET failed for {}: {}", shortCode, ex.getMessage());
            return Optional.empty();
        }
    }

    @Override
    public void put(String shortCode, String originalUrl) {
        try {
            redisTemplate.opsForValue().set(KEY_PREFIX + shortCode, originalUrl, ttl);
        } catch (Exception ex) {
            log.warn("Redis PUT failed for {}: {}", shortCode, ex.getMessage());
        }
    }

    @Override
    public void evict(String shortCode) {
        try {
            redisTemplate.delete(KEY_PREFIX + shortCode);
        } catch (Exception ex) {
            log.warn("Redis DELETE failed for {}: {}", shortCode, ex.getMessage());
        }
    }
}
