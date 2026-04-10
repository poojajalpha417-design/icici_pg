package com.eyoga.payment.util;

import lombok.extern.slf4j.Slf4j;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Placeholder for ICICI request signature generation.
 * Replace the HMAC_SHA256 implementation with the exact algorithm
 * specified in your ICICI integration document.
 */
@Slf4j
public final class SignatureUtil {

    private SignatureUtil() {}

    /**
     * Generates HMAC-SHA256 signature for a given payload and secret key.
     *
     * @param payload   the string to sign (typically sorted key=value pairs)
     * @param secretKey the ICICI-provided secret key
     * @return Base64-encoded HMAC-SHA256 signature
     */
    public static String generateHmacSha256(String payload, String secretKey) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec keySpec = new SecretKeySpec(
                    secretKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(keySpec);
            byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            log.error("Signature generation failed: {}", e.getMessage(), e);
            throw new RuntimeException("Signature generation failed", e);
        }
    }

    /**
     * Verifies an incoming ICICI callback signature.
     * Implement according to ICICI's callback verification spec.
     */
    public static boolean verifyCallbackSignature(String payload, String receivedSignature, String secretKey) {
        String expected = generateHmacSha256(payload, secretKey);
        return expected.equals(receivedSignature);
    }
}
