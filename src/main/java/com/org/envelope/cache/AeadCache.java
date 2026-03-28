package com.org.envelope.cache;

import com.google.crypto.tink.Aead;
import com.org.envelope.model.KeyEnum;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class AeadCache {
    private static class CacheEntry {
    Aead aead;
    long expiryMillis;

    CacheEntry(Aead aead, long ttlMillis) {
        this.aead = aead;
        this.expiryMillis = System.currentTimeMillis() + ttlMillis;
    }

    boolean isExpired() {
        return System.currentTimeMillis() > expiryMillis;
    }
}

    private final Map<KeyEnum, CacheEntry> cache = new ConcurrentHashMap<>();
    private final long ttlMillis;

    public AeadCache(long ttlMillis) {
        this.ttlMillis = ttlMillis;
    }

    public Aead get(KeyEnum key) {
        CacheEntry entry = cache.get(key);
        if (entry != null && !entry.isExpired()) {
            return entry.aead;
        }
        return null;
    }

    public void put(KeyEnum key, Aead aead) {
        cache.put(key, new CacheEntry(aead, ttlMillis));
    }

    public void invalidate(KeyEnum key) {
        cache.remove(key);
    }
}
