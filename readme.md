# GCP Envelope Encryption SDK

This SDK allows your Java application to securely encrypt/decrypt data using **envelope encryption** with **GCP KMS + GCS**.

## 1. Add SDK to Your Maven Project

```xml
<dependency>
    <groupId>com.x</groupId>
    <artifactId>envelope-sdk</artifactId>
    <version>1.0.0</version>
</dependency>
```

## 2. GCP Setup
### 2.1 Create KMS Key (HSM-backed)
```
gcloud kms keyrings create my-keyring --location=global
gcloud kms keys create my-key \
  --location=global \
  --keyring=my-keyring \
  --purpose=encryption \
  --protection-level=hsm
```
### 2.2 Create GCS Bucket
```
gsutil mb gs://your-bucket
```
### 2.3 Grant Service Account Permissions
```
gcloud iam service-accounts create stg-sa --display-name="STG Service Account"
gcloud iam service-accounts create prod-sa --display-name="PROD Service Account"
```
### 2.4 Grant Least-Privilege Roles
GCS read-only access
```
gcloud projects add-iam-policy-binding PROJECT_ID \
  --member="serviceAccount:stg-sa@PROJECT_ID.iam.gserviceaccount.com" \
  --role="roles/storage.objectViewer"
```

KMS decrypt access (specific keys)
```
gcloud projects add-iam-policy-binding PROJECT_ID \
  --member="serviceAccount:stg-sa@PROJECT_ID.iam.gserviceaccount.com" \
  --role="roles/cloudkms.cryptoKeyDecrypter"
```
## 3. Provide GCP Credentials (Local)
3.1 Environment Variable
```
export GOOGLE_APPLICATION_CREDENTIALS="/path/to/service-account.json"
```
SDK will automatically pick up credentials via StorageOptions.getDefaultInstance() and KeyManagementServiceClient.create().
3.2 Programmatic (optional)
```
Storage storage = StorageOptions.newBuilder()
        .setCredentials(ServiceAccountCredentials.fromStream(new FileInputStream("service-account.json")))
        .build()
        .getService();
```

## 4. Vault Integration (Recommended for STG/PROD)
Vault acts as a central credential broker for on-prem or CI/CD workloads.
### 4.1 Vault Setup

### 4.2 SDK Usage with Vault
SDK fetches short-lived credentials at runtime:
```
// Pseudo-code: fetch token from Vault
String jsonKey = vaultClient.readSecret("gcp-stg-sa"); // stored JSON content
GoogleCredentials credentials = ServiceAccountCredentials.fromStream(
        new ByteArrayInputStream(jsonKey.getBytes())
);
EnvelopeConfig config = new EnvelopeConfig.Builder()
        .credentials(credentials)
        .gcsBucket("your-bucket")
        .kmsKeyResource("projects/.../cryptoKeys/my-key")
        .build();
```

## 5. Encrypt/Decrypt Usage
```
EnvelopeService crypto = EnvelopeFactory.create(config);

// Encrypt
byte[] ciphertext = crypto.encrypt("Hello".getBytes(), KeyEnum.USER_DATA);

// Decrypt
byte[] plaintext = crypto.decrypt(ciphertext, KeyEnum.USER_DATA);
```

## 5. Key Rotation
Upload new wrapped DEK to GCS.
Update metadata.json with new currentVersion.
SDK automatically fetches the latest key on next cache refresh.
## 6. Notes
DEK never leaves SDK in plaintext.
AEAD cache is TTL-based for efficiency.
Works on Java 8+, J2EE, Spring Boot, or Android.