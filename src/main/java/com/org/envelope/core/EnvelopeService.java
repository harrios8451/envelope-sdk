package com.org.envelope.core;

import com.google.crypto.tink.Aead;
import com.org.envelope.model.KeyEnum;

public class EnvelopeService {
    private final KeyManager keyManager;

    public EnvelopeService(KeyManager keyManager) {
        this.keyManager = keyManager;
    }

    public byte[] encrypt(byte[] plaintext, KeyEnum key) throws Exception {
        Aead aead = keyManager.getAead(key);
        return aead.encrypt(plaintext, null);
    }

    public byte[] decrypt(byte[] ciphertext, KeyEnum key) throws Exception {
        Aead aead = keyManager.getAead(key);
        return aead.decrypt(ciphertext, null);
    }
}
