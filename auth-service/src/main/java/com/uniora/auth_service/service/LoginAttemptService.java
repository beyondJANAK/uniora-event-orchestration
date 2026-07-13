package com.uniora.auth_service.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
@RefreshScope
@RequiredArgsConstructor
public class LoginAttemptService {

    private final RedisTemplate<String, String> redisTemplate;

    @Value("${app.login-attempt.max-failures:5}")
    private int maxFailures;

    @Value("${app.login-attempt.lock-duration-minutes:15}")
    private long lockDurationMinutes;

    @Value("${app.account-activation.expiry-hours:48}")
    private long activationExpiryHours;

    private static final String FAIL_PREFIX  = "login:fail:";
    private static final String LOCK_PREFIX  = "login:lock:";
    private static final String RESET_PREFIX = "pwd:reset:";
    private static final String VERIFY_PREFIX = "email:verify:";
    private static final String ACTIVATE_PREFIX = "account:activate:";

    public boolean isLocked(String username) {
        return redisTemplate.hasKey(LOCK_PREFIX + username);
    }

    public void recordFailure(String username) {
        String key = FAIL_PREFIX + username;
        Long count = redisTemplate.opsForValue().increment(key);
        redisTemplate.expire(key, Duration.ofMinutes(lockDurationMinutes));
        if (count != null && count >= maxFailures) {
            redisTemplate.opsForValue().set(LOCK_PREFIX + username, "locked", Duration.ofMinutes(lockDurationMinutes));
            redisTemplate.delete(key);
        }
    }

    public void resetFailures(String username) {
        redisTemplate.delete(FAIL_PREFIX + username);
    }

    public String storePasswordResetToken(String username) {
        String token = UUID.randomUUID().toString();
        redisTemplate.opsForValue().set(RESET_PREFIX + token, username, Duration.ofMinutes(lockDurationMinutes));
        return token;
    }

    public String getUsernameByResetToken(String token) {
        return redisTemplate.opsForValue().get(RESET_PREFIX + token);
    }

    public void invalidateResetToken(String token) {
        redisTemplate.delete(RESET_PREFIX + token);
    }

    public String storeEmailVerifyToken(Long userId) {
        String token = UUID.randomUUID().toString();
        redisTemplate.opsForValue().set(VERIFY_PREFIX + token, String.valueOf(userId), Duration.ofHours(24));
        return token;
    }

    public Long getUserIdByVerifyToken(String token) {
        String val = redisTemplate.opsForValue().get(VERIFY_PREFIX + token);
        return val != null ? Long.valueOf(val) : null;
    }

    public void invalidateVerifyToken(String token) {
        redisTemplate.delete(VERIFY_PREFIX + token);
    }

    public String storeActivationToken(String username) {
        String token = UUID.randomUUID().toString();
        redisTemplate.opsForValue().set(ACTIVATE_PREFIX + token, username, Duration.ofHours(activationExpiryHours));
        return token;
    }

    public String getUsernameByActivationToken(String token) {
        return redisTemplate.opsForValue().get(ACTIVATE_PREFIX + token);
    }

    public void invalidateActivationToken(String token) {
        redisTemplate.delete(ACTIVATE_PREFIX + token);
    }
}
