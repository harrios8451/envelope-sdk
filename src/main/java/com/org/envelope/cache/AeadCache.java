package com.org.envelope.cache;

import com.google.crypto.tink.Aead;
import com.org.envelope.model.KeyEnum;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class AeadCache {
    private final Map<KeyEnum, Aead> cache = new ConcurrentHashMap<>();

    public Aead get(KeyEnum key) {
        return cache.get(key);
    }

    public void put(KeyEnum key, Aead aead) {
        cache.put(key, aead);
    }
}
