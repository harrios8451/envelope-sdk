package com.org.envelope.core;

import com.google.cloud.kms.v1.KeyManagementServiceClient;
import com.google.cloud.kms.v1.KeyManagementServiceSettings;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import com.org.envelope.cache.AeadCache;
import com.org.envelope.config.EnvelopeConfig;
import com.org.envelope.gcp.GcsKeyFetcher;
import com.org.envelope.gcp.KmsKeyUnwrapper;

public class EnvelopeFactory {
    public EnvelopeService create(EnvelopeConfig config) throws Exception {
        Storage storage = StorageOptions.newBuilder()
                .setCredentials(config.getCredentials())
                .build()
                .getService();

        KeyManagementServiceClient kmsClient =
                KeyManagementServiceClient.create(
                        KeyManagementServiceSettings.newBuilder()
                                .setCredentialsProvider(config::getCredentials)
                                .build()
                );

        GcsKeyFetcher fetcher = new GcsKeyFetcher(storage, config.getGcsBucket());

        KmsKeyUnwrapper unwrapper =
                new KmsKeyUnwrapper(kmsClient, config.getKmsKeyResource());

        AeadCache cache = new AeadCache(config.getCacheTtlMillis());

        KeyManager manager = new KeyManager(
                fetcher,
                unwrapper,
                new AeadProvider(),
                cache
        );

        return new EnvelopeService(manager);
    }
}
