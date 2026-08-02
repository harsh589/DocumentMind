package com.example.demo;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;



@Service
public class RateLimiterService {

    @Value("${docmind.rate-limit.requests-per-minute:10}")
    private int maxRequests;

    private final ConcurrentHashMap<String, AtomicInteger> requestCounts
            = new ConcurrentHashMap<>();

    private final ConcurrentHashMap<String, Long> windowStart
            = new ConcurrentHashMap<>();

    public void checkLimit(String userId) {
        long currentMinute = System.currentTimeMillis() / 60000;

        windowStart.putIfAbsent(userId, currentMinute);
        if (!windowStart.get(userId).equals(currentMinute)) {
            requestCounts.put(userId, new AtomicInteger(0));
            windowStart.put(userId, currentMinute);
        }

        requestCounts.putIfAbsent(userId, new AtomicInteger(0));
        int count = requestCounts.get(userId).incrementAndGet();

        if (count > maxRequests) {
            throw new RateLimitException(
                "Rate limit exceeded. Max " + maxRequests + " requests/minute allowed."
            );
        }
    }
}
