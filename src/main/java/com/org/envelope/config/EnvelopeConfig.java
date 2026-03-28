package com.org.envelope.config;

import com.google.auth.Credentials;

public class EnvelopeConfig {
    private final Credentials credentials;
    private final String gcsBucket;
    private final String kmsKeyResource;
    private final long cacheTtlMillis;

    private EnvelopeConfig(Builder builder) {
        this.credentials = builder.credentials;
        this.gcsBucket = builder.gcsBucket;
        this.kmsKeyResource = builder.kmsKeyResource;
        this.cacheTtlMillis = builder.cacheTtlMillis;
    }

    public Credentials getCredentials() {
        return credentials;
    }

    public String getGcsBucket() {
        return gcsBucket;
    }

    public String getKmsKeyResource() {
        return kmsKeyResource;
    }

    public long getCacheTtlMillis() {
        return cacheTtlMillis;
    }

    public static class Builder {
        private Credentials credentials;
        private String gcsBucket;
        private String kmsKeyResource;
        private long cacheTtlMillis = 5 * 60 * 1000; // default 5 min

        public Builder credentials(Credentials credentials) {
            this.credentials = credentials;
            return this;
        }

        public Builder gcsBucket(String bucket) {
            this.gcsBucket = bucket;
            return this;
        }

        public Builder kmsKeyResource(String resource) {
            this.kmsKeyResource = resource;
            return this;
        }

        public Builder cacheTtlMillis(long ttl) {
            this.cacheTtlMillis = ttl;
            return this;
        }

        public EnvelopeConfig build() {
            if (credentials == null || gcsBucket == null || kmsKeyResource == null) {
                throw new IllegalStateException("Missing required config");
            }
            return new EnvelopeConfig(this);
        }
    }
}
