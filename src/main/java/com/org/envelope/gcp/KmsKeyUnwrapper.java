package com.org.envelope.gcp;

import com.google.cloud.kms.v1.DecryptResponse;
import com.google.cloud.kms.v1.KeyManagementServiceClient;
import com.google.protobuf.ByteString;

import java.util.Base64;

public class KmsKeyUnwrapper {
    private final KeyManagementServiceClient kmsClient;
    private final String keyResource;

    public KmsKeyUnwrapper(KeyManagementServiceClient kmsClient, String keyResource) {
        this.kmsClient = kmsClient;
        this.keyResource = keyResource;
    }

    public byte[] unwrap(String wrappedKey) {
        DecryptResponse response = kmsClient.decrypt(
                keyResource,
                ByteString.copyFrom(Base64.getDecoder().decode(wrappedKey))
        );
        return response.getPlaintext().toByteArray();
    }
}
