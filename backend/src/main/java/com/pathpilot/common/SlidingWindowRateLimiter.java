package com.pathpilot.common;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Thread-safe in-memory sliding-window rate limiter with periodic stale-bucket eviction
 * to avoid unbounded heap growth across long-lived processes.
 */
public final class SlidingWindowRateLimiter {

    private static final int PRUNE_EVERY_CALLS = 256;
    private static final int PRUNE_SIZE_THRESHOLD = 512;

    private final int maxRequests;
    private final long windowMillis;
    private final ConcurrentHashMap<String, Deque<Long>> buckets = new ConcurrentHashMap<>();
    private final AtomicInteger checkCounter = new AtomicInteger();

    public SlidingWindowRateLimiter(int maxRequests, long windowSeconds) {
        this.maxRequests = Math.max(1, maxRequests);
        this.windowMillis = Math.max(1L, windowSeconds) * 1000L;
    }

    public Decision tryAcquire(String key) {
        return tryAcquire(key, System.currentTimeMillis());
    }

    Decision tryAcquire(String key, long nowMillis) {
        if (checkCounter.incrementAndGet() % PRUNE_EVERY_CALLS == 0 || buckets.size() >= PRUNE_SIZE_THRESHOLD) {
            pruneExpired(nowMillis);
        }

        Deque<Long> timestamps = buckets.computeIfAbsent(key, ignored -> new ArrayDeque<>());
        synchronized (timestamps) {
            long cutoff = nowMillis - windowMillis;
            while (!timestamps.isEmpty() && timestamps.peekFirst() <= cutoff) {
                timestamps.pollFirst();
            }
            if (timestamps.size() >= maxRequests) {
                long oldest = timestamps.peekFirst();
                long retryAfterSeconds = Math.max(1L, ((oldest + windowMillis) - nowMillis + 999L) / 1000L);
                return new Decision(false, retryAfterSeconds);
            }
            timestamps.addLast(nowMillis);
            return new Decision(true, 0L);
        }
    }

    void pruneExpired(long nowMillis) {
        long cutoff = nowMillis - windowMillis;
        buckets.entrySet().removeIf(entry -> {
            Deque<Long> deque = entry.getValue();
            synchronized (deque) {
                while (!deque.isEmpty() && deque.peekFirst() <= cutoff) {
                    deque.pollFirst();
                }
                return deque.isEmpty();
            }
        });
    }

    int bucketCount() {
        return buckets.size();
    }

    public void clearAll() {
        buckets.clear();
    }

    public record Decision(boolean allowed, long retryAfterSeconds) {
    }
}
