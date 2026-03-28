package com.org.envelope.core;

import com.google.crypto.tink.Aead;
import com.org.envelope.cache.AeadCache;
import com.org.envelope.gcp.GcsKeyFetcher;
import com.org.envelope.gcp.KmsKeyUnwrapper;
import com.org.envelope.model.KeyEnum;
import com.org.envelope.model.KeyMetadata;

public class KeyManager {
    private final GcsKeyFetcher fetcher;
    private final KmsKeyUnwrapper unwrapper;
    private final AeadProvider provider;
    private final AeadCache cache;

    public KeyManager(GcsKeyFetcher fetcher,
                      KmsKeyUnwrapper unwrapper,
                      AeadProvider provider,
                      AeadCache cache) {
        this.fetcher = fetcher;
        this.unwrapper = unwrapper;
        this.provider = provider;
        this.cache = cache;
    }

    public Aead getAead(KeyEnum keyEnum) throws Exception {
        Aead cached = cache.get(keyEnum);
        if (cached != null) return cached;

        // Cache miss or expired → fetch latest key
        KeyMetadata metadata = fetcher.fetchMetadata(keyEnum);
        String wrapped = metadata.versions.get(metadata.currentVersion);

        byte[] keyBytes = unwrapper.unwrap(wrapped);
        Aead aead = provider.getAead(keyBytes);

        cache.put(keyEnum, aead);
        return aead;
    }
}
