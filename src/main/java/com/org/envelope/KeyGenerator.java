package com.org.envelope;

import com.google.auth.Credentials;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.crypto.tink.CleartextKeysetHandle;
import com.google.crypto.tink.JsonKeysetWriter;
import com.google.crypto.tink.KeysetHandle;
import com.google.crypto.tink.aead.AeadConfig;
import com.google.crypto.tink.aead.PredefinedAeadParameters;
import com.org.envelope.config.EnvelopeConfig;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.GeneralSecurityException;

public class KeyGenerator {
    public static void main(String[] args) throws GeneralSecurityException, IOException {
        AeadConfig.register();

        KeysetHandle.Builder builder = KeysetHandle.newBuilder();

        KeysetHandle.Builder.Entry entry =
                KeysetHandle.generateEntryFromParameters(
                        PredefinedAeadParameters.AES256_GCM
                ).withRandomId();
        entry.makePrimary();
        builder.addEntry(entry);

        KeysetHandle keysetHandle = builder.build();

        try (OutputStream os = Files.newOutputStream(Paths.get("keyset.json"))) {
            CleartextKeysetHandle.write(
                    keysetHandle,
                    JsonKeysetWriter.withOutputStream(os)
            );
        }


    }
}
