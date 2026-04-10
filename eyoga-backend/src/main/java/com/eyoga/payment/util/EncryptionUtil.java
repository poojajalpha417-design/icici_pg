package com.eyoga.payment.util;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Arrays;
import java.util.Base64;

/**
 * ICICI Hybrid Encryption per spec:
 * 1. Generate random 16-byte session key + IV
 * 2. encryptedKey  = Base64(RSA/ECB/PKCS1Padding(sessionKey, ICICIPubKey))
 * 3. encryptedData = Base64(AES/CBC/PKCS5Padding(payload, sessionKey, IV))
 * 4. IV sent separately as Base64 in "iv" field (Recommended Approach - Option a)
 */
@Slf4j
public final class EncryptionUtil {

    private static final String CERT_PATH = "/icici_prod.cer";
    private static PublicKey cachedPublicKey;

    private EncryptionUtil() {}

    public static class EncryptedPayload {
        @JsonProperty("requestId")
        public String requestId;

        @JsonProperty("service")
        public String service;

        @JsonProperty("encryptedKey")
        @JsonAlias("encryptedkey")   // ICICI response uses lowercase 'k'
        public String encryptedKey;

        @JsonProperty("oaepHashingAlgorithm")
        public String oaepHashingAlgorithm;

        @JsonProperty("iv")
        public String iv;

        @JsonProperty("encryptedData")
        public String encryptedData;

        @JsonProperty("clientInfo")
        public String clientInfo;

        @JsonProperty("optionalParam")
        public String optionalParam;

        // For Jackson deserialization (ICICI response)
        public EncryptedPayload() {}

        // For building outgoing request payload
        public EncryptedPayload(String requestId, String encryptedKey, String iv, String encryptedData) {
            this.requestId = requestId;
            this.service = "MandateQR";
            this.encryptedKey = encryptedKey;
            this.oaepHashingAlgorithm = "NONE";
            this.iv = iv;
            this.encryptedData = encryptedData;
            this.clientInfo = "";
            this.optionalParam = "";
        }
    }

    public static EncryptedPayload encrypt(String plainJson, String requestId) {
        return encrypt(plainJson, requestId, false);
    }

    /**
     * Mode A (embedIvInEncryptedData=false): IV sent separately in "iv" field.
     * Mode B (embedIvInEncryptedData=true):  IV prepended inside encryptedData, "iv" field is empty.
     */
    public static EncryptedPayload encrypt(String plainJson, String requestId, boolean embedIvInEncryptedData) {
        try {
            // 1. Generate AES-128 session key
            KeyGenerator keyGen = KeyGenerator.getInstance("AES");
            keyGen.init(128, new SecureRandom());
            SecretKey aesKey = keyGen.generateKey();

            // 2. Generate random 16-byte IV
            byte[] ivBytes = new byte[16];
            new SecureRandom().nextBytes(ivBytes);
            String ivBase64 = Base64.getEncoder().encodeToString(ivBytes);
            log.info(">>> [2a] raw IV (Base64): {}", ivBase64);

            // 3. Encrypt payload with AES/CBC/PKCS5Padding
            Cipher aesCipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            aesCipher.init(Cipher.ENCRYPT_MODE, aesKey, new IvParameterSpec(ivBytes));
            byte[] cipherBytes = aesCipher.doFinal(plainJson.getBytes("UTF-8"));
            log.info(">>> [2b] ciphertext before prepend (Base64): {}", Base64.getEncoder().encodeToString(cipherBytes));

            // 4. RSA-encrypt session key
            Cipher rsaCipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            rsaCipher.init(Cipher.ENCRYPT_MODE, getPublicKey());
            String encryptedKeyB64 = Base64.getEncoder().encodeToString(rsaCipher.doFinal(aesKey.getEncoded()));

            String encryptedData;
            String ivField;

            if (embedIvInEncryptedData) {
                // Mode B: prepend IV bytes to ciphertext, then Base64 encode
                byte[] ivPlusCipher = new byte[ivBytes.length + cipherBytes.length];
                System.arraycopy(ivBytes,    0, ivPlusCipher, 0,             ivBytes.length);
                System.arraycopy(cipherBytes, 0, ivPlusCipher, ivBytes.length, cipherBytes.length);
                encryptedData = Base64.getEncoder().encodeToString(ivPlusCipher);
                ivField = "";
                log.info(">>> [2c] Mode B — encryptedData (iv+cipher, Base64): {}", encryptedData);
            } else {
                // Mode A: ciphertext only, IV sent separately
                encryptedData = Base64.getEncoder().encodeToString(cipherBytes);
                ivField = ivBase64;
                log.info(">>> [2c] Mode A — encryptedData (cipher only, Base64): {}", encryptedData);
            }

            return new EncryptedPayload(requestId, encryptedKeyB64, ivField, encryptedData);

        } catch (Exception e) {
            log.error("ICICI payload encryption failed: {}", e.getMessage(), e);
            throw new RuntimeException("Encryption failed: " + e.getMessage(), e);
        }
    }

    private static final String PRIVATE_KEY_PATH = "/eyoga_private.pem";
    private static PrivateKey cachedPrivateKey = null;

    /**
     * Decrypt ICICI response.
     * ICICI response mein iv="" (empty) hota hai.
     * Isliye IV = first 16 bytes of encryptedData (Option b per spec).
     *
     * Steps:
     * 1. encryptedKey (Base64) → RSA decrypt using our private key → AES session key bytes
     * 2. encryptedData (Base64) decode → first 16 bytes = IV, rest = ciphertext
     * 3. AES/CBC/PKCS5Padding decrypt (session key + IV) → plain JSON string
     */
    public static String decrypt(String encryptedKeyB64, String encryptedDataB64) {
        try {
            // Step 1: Base64 decode encryptedData — first 16 bytes = IV, rest = ciphertext
            byte[] dataBytes = Base64.getDecoder().decode(encryptedDataB64);
            byte[] iv         = Arrays.copyOfRange(dataBytes, 0, 16);
            byte[] cipherText = Arrays.copyOfRange(dataBytes, 16, dataBytes.length);

            log.info("Response decryption: iv={}", Base64.getEncoder().encodeToString(iv));

            // Step 2: RSA/ECB/PKCS1Padding decrypt encryptedKey → session key bytes (no extra Base64 decode)
            Cipher rsa = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            rsa.init(Cipher.DECRYPT_MODE, getPrivateKey());
            byte[] sessionKey = rsa.doFinal(Base64.getDecoder().decode(encryptedKeyB64));

            // Step 3: AES/CBC/PKCS5Padding decrypt
            Cipher aes = Cipher.getInstance("AES/CBC/PKCS5Padding");
            aes.init(Cipher.DECRYPT_MODE,
                    new SecretKeySpec(sessionKey, "AES"),
                    new IvParameterSpec(iv));
            byte[] decrypted = aes.doFinal(cipherText);

            String result = new String(decrypted, StandardCharsets.UTF_8);
            log.info("Response decrypted successfully");
            return result;

        } catch (Exception e) {
            log.error("ICICI response decryption failed: {}", e.getMessage(), e);
            return null;
        }
    }

    private static synchronized PrivateKey getPrivateKey() throws Exception {
        if (cachedPrivateKey != null) return cachedPrivateKey;
        try (InputStream is = EncryptionUtil.class.getResourceAsStream(PRIVATE_KEY_PATH)) {
            if (is == null) throw new RuntimeException("Private key not found at " + PRIVATE_KEY_PATH);
            String pem = new String(is.readAllBytes(), StandardCharsets.UTF_8)
                    .replace("-----BEGIN PRIVATE KEY-----", "")
                    .replace("-----END PRIVATE KEY-----", "")
                    .replaceAll("\\s", "");
            byte[] keyBytes = Base64.getDecoder().decode(pem);
            cachedPrivateKey = KeyFactory.getInstance("RSA")
                    .generatePrivate(new PKCS8EncodedKeySpec(keyBytes));
            log.info("RSA private key loaded");
            return cachedPrivateKey;
        }
    }

    private static synchronized PublicKey getPublicKey() throws Exception {
        if (cachedPublicKey != null) return cachedPublicKey;
        try (InputStream is = EncryptionUtil.class.getResourceAsStream(CERT_PATH)) {
            if (is == null) throw new RuntimeException("ICICI certificate not found at " + CERT_PATH);
            CertificateFactory cf = CertificateFactory.getInstance("X.509");
            X509Certificate cert = (X509Certificate) cf.generateCertificate(is);
            cachedPublicKey = cert.getPublicKey();
            log.info("ICICI RSA public key loaded from certificate");
            return cachedPublicKey;
        }
    }
}
