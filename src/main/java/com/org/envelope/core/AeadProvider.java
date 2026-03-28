package com.org.envelope.core;

import com.google.crypto.tink.*;
import com.google.crypto.tink.aead.AeadConfig;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.security.GeneralSecurityException;

public class AeadProvider {
    static {
        try {
            AeadConfig.register();
        } catch (GeneralSecurityException e) {
            throw new RuntimeException(e);
        }
    }

    public Aead getAead(byte[] keyBytes) throws GeneralSecurityException, IOException {
        KeysetHandle handle = CleartextKeysetHandle.read(
                JsonKeysetReader.withInputStream(new ByteArrayInputStream(keyBytes))
        );
        return handle.getPrimitive(RegistryConfiguration.get(), Aead.class);
    }
}
