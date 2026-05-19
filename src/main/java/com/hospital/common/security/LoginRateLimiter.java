package com.hospital.common.security;

import org.springframework.stereotype.Component;

import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

/**
 * 登录速率限制：同一 IP+用户名 每分钟最多5次尝试。
 */
@Component
public class LoginRateLimiter {

    private static final int MAX_ATTEMPTS = 5;
    private static final long WINDOW_MS = 60_000;

    private final ConcurrentHashMap<String, Deque<Long>> attempts = new ConcurrentHashMap<>();

    public boolean isBlocked(String key) {
        cleanup(key);
        Deque<Long> timestamps = attempts.get(key);
        return timestamps != null && timestamps.size() >= MAX_ATTEMPTS;
    }

    public void recordAttempt(String key) {
        attempts.computeIfAbsent(key, k -> new ConcurrentLinkedDeque<>()).add(System.currentTimeMillis());
    }

    private void cleanup(String key) {
        Deque<Long> timestamps = attempts.get(key);
        if (timestamps != null) {
            long cutoff = System.currentTimeMillis() - WINDOW_MS;
            while (!timestamps.isEmpty() && timestamps.peekFirst() < cutoff) {
                timestamps.pollFirst();
            }
            if (timestamps.isEmpty()) {
                attempts.remove(key);
            }
        }
    }
}
