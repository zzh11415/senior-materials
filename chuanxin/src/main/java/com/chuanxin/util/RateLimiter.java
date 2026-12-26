package com.chuanxin.util;

import com.chuanxin.common.BizException;
import com.chuanxin.common.ResultCode;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 简单的内存限流（按 key 的滑动窗口），单机足够；集群部署需换 Redis。
 */
public final class RateLimiter {

    private static final Map<String, Deque<Long>> HITS = new ConcurrentHashMap<>();

    private RateLimiter() {
    }

    /**
     * @param key           限流维度，如 IP / 邮箱
     * @param max           窗口内最大次数
     * @param windowSeconds 窗口秒数
     */
    public static void checkLimit(String key, int max, long windowSeconds) {
        long now = System.currentTimeMillis();
        Deque<Long> hits = HITS.computeIfAbsent(key, k -> new ArrayDeque<>());
        synchronized (hits) {
            while (!hits.isEmpty() && now - hits.peekFirst() > windowSeconds * 1000) {
                hits.pollFirst();
            }
            if (hits.size() >= max) {
                throw new BizException(ResultCode.RATE_LIMITED);
            }
            hits.addLast(now);
        }
    }
}
