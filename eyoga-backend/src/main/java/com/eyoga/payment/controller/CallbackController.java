package com.eyoga.payment.controller;

import com.eyoga.payment.dto.icici.IciciCallbackRequest;
import com.eyoga.payment.service.PaymentService;
import com.eyoga.payment.util.EncryptionUtil;
import com.eyoga.payment.util.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class CallbackController {

    private final PaymentService paymentService;

    /**
     * POST /api/payment/callback
     * Receives ICICI UPI mandate callback.
     * Always returns 200 OK to prevent ICICI from retrying on network errors.
     */
    @PostMapping("/callback")
    public ResponseEntity<Map<String, String>> handleCallback(
            @RequestBody EncryptionUtil.EncryptedPayload encryptedPayload) {

        log.info("ICICI callback received (encrypted)");
        try {
            String decrypted = EncryptionUtil.decrypt(
                    encryptedPayload.encryptedKey,
                    encryptedPayload.encryptedData);

            if (decrypted == null) {
                log.error("ICICI callback decryption failed");
                return ResponseEntity.ok(Map.of("status", "received"));
            }

            log.info("ICICI callback decrypted: {}", decrypted);
            IciciCallbackRequest callbackRequest = JsonUtil.fromJson(decrypted, IciciCallbackRequest.class);
            log.info("ICICI callback: merchantTranId={}, txnStatus={}",
                    callbackRequest.getMerchantTranId(), callbackRequest.getTxnStatus());

            paymentService.processCallback(callbackRequest, decrypted);
        } catch (Exception e) {
            log.error("Error processing ICICI callback: {}", e.getMessage(), e);
        }

        return ResponseEntity.ok(Map.of("status", "received"));
    }

    /**
     * POST /api/payment/icici/callback
     * Production ICICI callback URL.
     */
    @PostMapping("/icici/callback")
    public ResponseEntity<Map<String, String>> handleIciciCallback(
            @RequestBody EncryptionUtil.EncryptedPayload encryptedPayload) {
        return handleCallback(encryptedPayload);
    }

    /**
     * GET /api/payment/success
     * Browser redirect landing page after successful payment.
     */
    @GetMapping("/success")
    public ResponseEntity<Map<String, String>> paymentSuccess(
            @RequestParam(required = false) String merchantTranId) {
        log.info("Payment success redirect: merchantTranId={}", merchantTranId);
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Payment successful. Your subscription is now active.",
                "merchantTranId", merchantTranId != null ? merchantTranId : ""
        ));
    }

    /**
     * GET /api/payment/failure
     * Browser redirect landing page after failed payment.
     */
    @GetMapping("/failure")
    public ResponseEntity<Map<String, String>> paymentFailure(
            @RequestParam(required = false) String merchantTranId) {
        log.info("Payment failure redirect: merchantTranId={}", merchantTranId);
        return ResponseEntity.ok(Map.of(
                "status", "failure",
                "message", "Payment failed or was cancelled. Please try again.",
                "merchantTranId", merchantTranId != null ? merchantTranId : ""
        ));
    }
}
