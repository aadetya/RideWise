package com.airtribe.ridewise.util;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public final class IdGenerator {
    private final Map<String, AtomicInteger> counters = new ConcurrentHashMap<>();

    public String generateId(String prefix) {
        if (prefix == null || prefix.trim().isEmpty()) {
            throw new IllegalArgumentException("ID prefix must not be blank.");
        }
        String cleanPrefix = prefix.trim().toUpperCase();
        int nextValue = counters.computeIfAbsent(cleanPrefix, key -> new AtomicInteger()).incrementAndGet();
        return cleanPrefix + "-" + nextValue;
    }
}
