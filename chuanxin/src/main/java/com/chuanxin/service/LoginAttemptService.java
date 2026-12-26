package com.chuanxin.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 登录失败计数：5 次失败锁定 15 分钟（防暴力破解）
 */
@Service
public class LoginAttemptService {

    private static final int MAX_ATTEMPTS = 5;
    private static final long LOCK_MILLIS = 15 * 60 * 1000L;

    private final Map<String, Integer> attempts = new ConcurrentHashMap<>();
    private final Map<String, Long> lockedUntil = new ConcurrentHashMap<>();

    public boolean isLocked(String username) {
        Long until = lockedUntil.get(username);
        if (until == null) {
            return false;
        }
        if (until < System.currentTimeMillis()) {
            lockedUntil.remove(username);
            attempts.remove(username);
            return false;
        }
        return true;
    }

    public long remainingLockSeconds(String username) {
        Long until = lockedUntil.get(username);
        if (until == null) {
            return 0;
        }
        return Math.max(0, (until - System.currentTimeMillis()) / 1000);
    }

    public void recordFailure(String username) {
        int count = attempts.merge(username, 1, Integer::sum);
        if (count >= MAX_ATTEMPTS) {
            lockedUntil.put(username, System.currentTimeMillis() + LOCK_MILLIS);
        }
    }

    public void recordSuccess(String username) {
        attempts.remove(username);
        lockedUntil.remove(username);
    }
}
