package com.eyoga.payment.controller;

import com.eyoga.payment.dto.request.InitiatePaymentRequest;
import com.eyoga.payment.dto.response.ApiResponse;
import com.eyoga.payment.dto.response.InitiatePaymentResponse;
import com.eyoga.payment.dto.response.PaymentStatusResponse;
import com.eyoga.payment.dto.response.PortalResponse;
import com.eyoga.payment.service.PaymentService;
import com.eyoga.payment.service.PortalService;
import com.eyoga.payment.service.SubscriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PortalService portalService;
    private final PaymentService paymentService;
    private final SubscriptionService subscriptionService;

    @Value("${eyoga.portal-id:1}")
    private Long defaultPortalId;

    /**
     * GET /api/payment/portal/{portalId}?clickid={clickId}
     * Returns portal config with dynamic plan pricing.
     */
    @GetMapping("/portal/{portalId}")
    public ResponseEntity<PortalResponse> getPortalConfig(
            @PathVariable Long portalId,
            @RequestParam(required = false) String clickid) {
        log.info("Portal config request: portalId={}, clickId={}", portalId, clickid);
        return ResponseEntity.ok(portalService.getPortalConfig(portalId, clickid));
    }

    /**
     * POST /api/payment/initiate
     * Initiates a UPI recurring mandate via ICICI.
     */
    @PostMapping("/initiate")
    public ResponseEntity<InitiatePaymentResponse> initiatePayment(
            @Valid @RequestBody InitiatePaymentRequest request) {
        log.info("Payment initiate request: mobile={}, plan={}, portalId={}",
                request.getMobile(), request.getPlanCode(), request.getPortalId());
        return ResponseEntity.ok(paymentService.initiatePayment(request));
    }

    /**
     * GET /api/payment/subscription/status?mobile={mobile}&portalId={portalId}
     * Checks if a mobile has an active subscription — used on app load to skip login.
     */
    @GetMapping("/subscription/status")
    public ResponseEntity<Map<String, Object>> getSubscriptionStatus(
            @RequestParam String mobile,
            @RequestParam(required = false) Long portalId) {
        Long pid = portalId != null ? portalId : defaultPortalId;
        boolean active = subscriptionService.getActiveSubscription(mobile, pid).isPresent();
        return ResponseEntity.ok(Map.of("subscriptionActive", active, "mobile", mobile));
    }

    /**
     * GET /api/payment/status/{merchantTranId}
     * Returns current payment and subscription status.
     */
    @GetMapping("/status/{merchantTranId}")
    public ResponseEntity<PaymentStatusResponse> getPaymentStatus(
            @PathVariable String merchantTranId) {
        log.info("Payment status request: merchantTranId={}", merchantTranId);
        return ResponseEntity.ok(paymentService.getPaymentStatus(merchantTranId));
    }
}
