package com.uniora.ems.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

// Generic, business-agnostic Redis helper - wraps RedisTemplate<String, String> so callers
// (e.g. StaffOtpService) never touch RedisTemplate/opsForValue directly.
@Service
@RequiredArgsConstructor
public class RedisService {

    private final RedisTemplate<String, String> redisTemplate;

    public void set(String key, String value, Duration ttl) {
        redisTemplate.opsForValue().set(key, value, ttl);
    }

    public String get(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    public boolean hasKey(String key) {
        return redisTemplate.hasKey(key);
    }

    public void delete(String key) {
        redisTemplate.delete(key);
    }

    public void expire(String key, Duration ttl) {
        redisTemplate.expire(key, ttl);
    }

    public Long increment(String key) {
        return redisTemplate.opsForValue().increment(key);
    }

    // Increments key, and if this is the first increment in the window (value == 1),
    // applies ttl - the standard pattern for a rolling fixed-window rate-limit counter.
    public long incrementWithTtlOnFirst(String key, Duration ttl) {
        Long count = increment(key);
        long value = count != null ? count : 1L;
        if (value == 1L) {
            expire(key, ttl);
        }
        return value;
    }
}
