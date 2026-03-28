package com.org.envelope.gcp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.cloud.storage.Blob;
import com.google.cloud.storage.Storage;
import com.org.envelope.model.KeyEnum;
import com.org.envelope.model.KeyMetadata;

import java.io.IOException;

public class GcsKeyFetcher {
    private final Storage storage;
    private final String bucket;

    public GcsKeyFetcher(Storage storage, String bucket) {
        this.storage = storage;
        this.bucket = bucket;
    }

    public KeyMetadata fetchMetadata(KeyEnum keyEnum) throws IOException {
        String path = "keys/" + keyEnum.name() + "/metadata.json";
        Blob blob = storage.get(bucket, path);
        return new ObjectMapper().readValue(blob.getContent(), KeyMetadata.class);
    }
}
