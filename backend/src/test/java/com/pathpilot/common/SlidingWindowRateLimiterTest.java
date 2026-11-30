package com.pathpilot.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SlidingWindowRateLimiterTest {

    @Test
    void enforcesWindowAndPrunesExpiredBuckets() {
        SlidingWindowRateLimiter limiter = new SlidingWindowRateLimiter(2, 60);

        assertTrue(limiter.tryAcquire("ip-1", 1_000L).allowed());
        assertTrue(limiter.tryAcquire("ip-1", 2_000L).allowed());

        SlidingWindowRateLimiter.Decision blocked = limiter.tryAcquire("ip-1", 3_000L);
        assertFalse(blocked.allowed());
        assertEquals(58L, blocked.retryAfterSeconds());

        assertTrue(limiter.tryAcquire("ip-2", 5_000L).allowed());
        assertEquals(2, limiter.bucketCount());

        limiter.pruneExpired(100_000L);
        assertEquals(0, limiter.bucketCount());
        assertTrue(limiter.tryAcquire("ip-1", 100_000L).allowed());
    }
}
