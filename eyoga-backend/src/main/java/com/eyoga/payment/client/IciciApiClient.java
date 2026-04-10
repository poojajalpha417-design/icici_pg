package com.eyoga.payment.client;

import com.eyoga.payment.dto.icici.*;
import com.eyoga.payment.exception.PaymentIntegrationException;
import com.eyoga.payment.util.EncryptionUtil;
import com.eyoga.payment.util.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
public class IciciApiClient {

    private final RestTemplate restTemplate;

    @Value("${eyoga.icici.base-url}")
    private String baseUrl;

    @Value("${eyoga.icici.mandate-qr-path}")
    private String mandateQrPath;

    @Value("${eyoga.icici.transaction-status-path}")
    private String transactionStatusPath;

    @Value("${eyoga.icici.api-key}")
    private String apiKey;

    @Value("${eyoga.icici.embed-iv-in-encrypted-data:false}")
    private boolean embedIvInEncryptedData;

    public IciciApiClient(@Qualifier("iciciRestTemplate") RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public IciciMandateQrResponse createMandateQr(IciciMandateQrRequest request) {
        String url = baseUrl + mandateQrPath;
        log.info("Calling ICICI MandateQR: {} | merchantTranId={}", url, request.getMerchantTranId());

        // [1] Plain payload
        String plainJson = JsonUtil.toJson(request);
        log.info(">>> [1] Plain payload: {}", plainJson);

        // [2] Encrypt
        EncryptionUtil.EncryptedPayload encrypted = EncryptionUtil.encrypt(plainJson, request.getMerchantTranId(), embedIvInEncryptedData);
        log.info(">>> [2] encryptedKey: {}", encrypted.encryptedKey);
        log.info(">>> [2] iv: '{}'", encrypted.iv);
        log.info(">>> [2] encryptedData: {}", encrypted.encryptedData);

        // [3] Final JSON sent to ICICI
        String finalJson = JsonUtil.toJson(encrypted);
        log.info(">>> [3] Final JSON sent to ICICI: {}", finalJson);

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    url, HttpMethod.POST,
                    new HttpEntity<>(encrypted, buildHeaders()),
                    String.class
            );
            String rawBody = response.getBody();

            // [4] Raw response
            log.info(">>> [4] ICICI raw response (success): {}", rawBody);

            EncryptionUtil.EncryptedPayload encryptedResponse = JsonUtil.fromJson(rawBody, EncryptionUtil.EncryptedPayload.class);
            if (encryptedResponse != null && encryptedResponse.encryptedData != null) {
                String decrypted = EncryptionUtil.decrypt(encryptedResponse.encryptedKey, encryptedResponse.encryptedData);
                if (decrypted != null) {
                    log.info(">>> [5] ICICI decrypted response: {}", decrypted);
                    IciciMandateQrResponse body = JsonUtil.fromJson(decrypted, IciciMandateQrResponse.class);
                    log.info(">>> [5] actCode={}, refId={}, success={}",
                            body != null ? body.getActCode() : "null",
                            body != null ? body.getRefId() : "null",
                            body != null ? body.getSuccess() : "null");
                    return body;
                } else {
                    log.warn(">>> [5] Decryption returned null — private key needed. Raw encrypted response logged above.");
                }
            }
            return JsonUtil.fromJson(rawBody, IciciMandateQrResponse.class);

        } catch (RestClientException e) {
            // [6] Raw error body — VERY IMPORTANT
            log.error(">>> [6] ICICI raw error body: {}", e.getMessage());
            throw new PaymentIntegrationException(
                    "Failed to reach ICICI payment gateway: " + e.getMessage(), e);
        }
    }

    public IciciStatusResponse getTransactionStatus(IciciStatusRequest request) {
        String url = baseUrl + transactionStatusPath;
        log.info("Calling ICICI TransactionStatus: {} | merchantTranId={}", url, request.getMerchantTranId());

        String plainJson = JsonUtil.toJson(request);
        EncryptionUtil.EncryptedPayload encrypted = EncryptionUtil.encrypt(plainJson, request.getMerchantTranId(), embedIvInEncryptedData);

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    url, HttpMethod.POST,
                    new HttpEntity<>(encrypted, buildHeaders()),
                    String.class
            );
            String rawBody = response.getBody();
            log.info(">>> ICICI TransactionStatus raw response: {}", rawBody);

            EncryptionUtil.EncryptedPayload encryptedResponse = JsonUtil.fromJson(rawBody, EncryptionUtil.EncryptedPayload.class);
            if (encryptedResponse != null && encryptedResponse.encryptedData != null) {
                String decrypted = EncryptionUtil.decrypt(encryptedResponse.encryptedKey, encryptedResponse.encryptedData);
                if (decrypted != null) {
                    log.info(">>> ICICI TransactionStatus decrypted: {}", decrypted);
                    IciciStatusResponse body = JsonUtil.fromJson(decrypted, IciciStatusResponse.class);
                    log.info(">>> ICICI TransactionStatus status={}", body != null ? body.getStatus() : "null");
                    return body;
                }
            }
            return JsonUtil.fromJson(rawBody, IciciStatusResponse.class);
        } catch (RestClientException e) {
            log.error(">>> ICICI TransactionStatus raw error body: {}", e.getMessage());
            throw new PaymentIntegrationException(
                    "Failed to fetch status from ICICI: " + e.getMessage(), e);
        }
    }

    private HttpHeaders buildHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("apikey", apiKey);
        return headers;
    }
}
