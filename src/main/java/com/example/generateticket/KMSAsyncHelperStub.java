package com.example.generateticket;

import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.kms.AWSKMS;
import com.amazonaws.services.kms.AWSKMSClientBuilder;
import com.amazonaws.services.kms.model.EncryptRequest;
import com.amazonaws.services.kms.model.EncryptResult;
import com.amazonaws.services.kms.model.DecryptRequest;
import com.amazonaws.services.kms.model.DecryptResult;
import java.nio.ByteBuffer;
import java.util.Base64;

public class KMSAsyncHelperStub {
    private final AWSKMS kms;
    private final String keyAlias;
    private final Regions region;

    public KMSAsyncHelperStub(Regions region, String keyAlias) {
        this.region = region;
        this.keyAlias = keyAlias;
        this.kms = AWSKMSClientBuilder.standard()
                .withRegion(region)
                .withCredentials(DefaultAWSCredentialsProviderChain.getInstance())
                .build();
    }

    public String getAPITicket() {
        long now = System.currentTimeMillis();
        long expiry = now + 15 * 60 * 1000; // 15 minutes from now
        String expires = String.valueOf(expiry);
        ByteBuffer plaintext = ByteBuffer.wrap(expires.getBytes());
        EncryptRequest req = new EncryptRequest()
                .withKeyId("alias/" + keyAlias)
                .withPlaintext(plaintext);
        EncryptResult result = kms.encrypt(req);
        String encryptedNow = Base64.getUrlEncoder().encodeToString(result.getCiphertextBlob().array());
        // For demo, use dummy key id (in real, fetch from result or config)
        String keyId = keyAlias;
        return String.format("api:kms:%s:%s:%s", region.getName(), keyId, encryptedNow);
    }

    public void validateAPITicket(String ticket) {
        if (ticket == null || !ticket.startsWith("api:kms:")) {
            throw new IllegalArgumentException("Invalid API ticket");
        }
        String[] parts = ticket.split(":");
        if (parts.length != 5) throw new IllegalArgumentException("Malformed ticket");
        String encryptedExpiry = parts[4];
        byte[] encryptedBytes = Base64.getUrlDecoder().decode(encryptedExpiry);
        DecryptRequest req = new DecryptRequest().withCiphertextBlob(ByteBuffer.wrap(encryptedBytes));
        DecryptResult result = kms.decrypt(req);
        String expiryStr = new String(result.getPlaintext().array());
        long expiry = Long.parseLong(expiryStr);
        if (expiry < System.currentTimeMillis()) {
            throw new IllegalArgumentException("API ticket has expired");
        }
    }
}
