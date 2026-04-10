package com.eyoga.payment.controller;

import com.eyoga.payment.dto.request.VideoAccessRequest;
import com.eyoga.payment.dto.response.SubscriptionDetailResponse;
import com.eyoga.payment.dto.response.VideoAccessResponse;
import com.eyoga.payment.service.SubscriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/subscription")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @Value("${eyoga.portal-id:1}")
    private Long defaultPortalId;

    /**
     * POST /api/subscription/access
     * Checks if a mobile number has an active subscription to access a video.
     * Logs every access attempt in video_access_logs.
     *
     * Request:  { "mobile": "9876543210", "videoId": "video-1" }
     * Response: { "allowed": true, "subscriptionStatus": "ACTIVE", "planCode": "WEEKLY", "endDate": "2026-03-30" }
     */
    @PostMapping("/access")
    public ResponseEntity<VideoAccessResponse> checkVideoAccess(
            @Valid @RequestBody VideoAccessRequest request) {
        log.info("Video access check: mobile={}, videoId={}", request.getMobile(), request.getVideoId());
        return ResponseEntity.ok(
                subscriptionService.checkVideoAccess(request.getMobile(), request.getVideoId(), defaultPortalId));
    }

    /**
     * GET /api/subscription/{mobile}
     * Returns active subscription details — plan, expiry, mandate status, UMN.
     * Used by frontend to show "My Account" / subscription info screen.
     *
     * Response: { "mobile": "9876543210", "status": "ACTIVE", "planCode": "WEEKLY",
     *             "planName": "Weekly Plan", "amount": "79", "startDate": "2026-03-23",
     *             "endDate": "2026-03-30", "mandateStatus": "CREATED", "umn": "abc@upi" }
     */
    @GetMapping("/{mobile}")
    public ResponseEntity<SubscriptionDetailResponse> getSubscriptionDetail(
            @PathVariable String mobile) {
        log.info("Subscription detail request: mobile={}", mobile);
        return ResponseEntity.ok(
                subscriptionService.getSubscriptionDetail(mobile, defaultPortalId));
    }
}
