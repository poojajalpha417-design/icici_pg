package com.eyoga.payment.service;

import com.eyoga.payment.dto.response.SubscriptionDetailResponse;
import com.eyoga.payment.dto.response.VideoAccessResponse;
import com.eyoga.payment.entity.*;
import com.eyoga.payment.enums.SubscriptionStatus;
import com.eyoga.payment.repository.*;
import com.eyoga.payment.util.DateUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final VideoAccessLogRepository videoAccessLogRepository;
    private final PlanRepository planRepository;
    private final MandateRepository mandateRepository;

    // ── Activate Subscription ─────────────────────────────────

    /**
     * Creates or renews a subscription after a successful mandate callback.
     * Idempotent — repeated calls for the same mandateId do not create duplicates.
     */
    @Transactional
    public Subscription activateSubscription(PaymentTransaction txn, Mandate mandate, Long portalId) {
        Optional<Subscription> existing = subscriptionRepository
                .findTopByMobileAndPortalIdAndStatusOrderByEndDateDesc(
                        txn.getMobile(), portalId, SubscriptionStatus.ACTIVE.name());

        if (existing.isPresent()
                && existing.get().getMandateId() != null
                && existing.get().getMandateId().equals(mandate.getId())) {
            log.info("Subscription already active for mobile={}, mandateId={} — skipping duplicate",
                    txn.getMobile(), mandate.getId());
            return existing.get();
        }

        Plan plan = planRepository
                .findByPortalIdAndPlanCodeAndActiveTrue(portalId, txn.getPlanCode())
                .orElseThrow(() -> new RuntimeException("Plan not found: " + txn.getPlanCode()));

        LocalDate startDate = LocalDate.now();
        LocalDate endDate   = startDate.plusDays(plan.getValidityDays());

        Subscription subscription = Subscription.builder()
                .mobile(txn.getMobile())
                .portalId(portalId)
                .planCode(txn.getPlanCode())
                .amount(txn.getAmount())
                .startDate(startDate)
                .endDate(endDate)
                .status(SubscriptionStatus.ACTIVE.name())
                .mandateId(mandate.getId())
                .lastPaymentTransactionId(txn.getId())
                .build();

        Subscription saved = subscriptionRepository.save(subscription);
        log.info("Subscription activated: mobile={}, plan={}, endDate={}",
                txn.getMobile(), txn.getPlanCode(), endDate);
        return saved;
    }

    // ── Video Access Check (public — logs every call) ─────────

    /**
     * Checks subscription and logs the video access attempt.
     * Called by POST /api/subscription/access from the frontend.
     */
    @Transactional
    public VideoAccessResponse checkVideoAccess(String mobile, String videoId, Long portalId) {
        Optional<Subscription> activeSub = findActiveSub(mobile, portalId);
        boolean allowed = activeSub.isPresent();

        VideoAccessLog accessLog = VideoAccessLog.builder()
                .mobile(mobile)
                .videoId(videoId)
                .accessGranted(allowed)
                .planCode(activeSub.map(Subscription::getPlanCode).orElse(null))
                .subscriptionId(activeSub.map(Subscription::getId).orElse(null))
                .build();
        videoAccessLogRepository.save(accessLog);

        if (allowed) {
            Subscription sub = activeSub.get();
            return VideoAccessResponse.builder()
                    .allowed(true)
                    .message("Access granted")
                    .subscriptionStatus(sub.getStatus())
                    .planCode(sub.getPlanCode())
                    .endDate(DateUtil.toIsoDate(sub.getEndDate()))
                    .build();
        }

        return VideoAccessResponse.builder()
                .allowed(false)
                .message("No active subscription found. Please subscribe to watch.")
                .subscriptionStatus("NONE")
                .build();
    }

    // ── Internal Active Check (no logging) ───────────────────

    /**
     * Lightweight check used internally by PaymentService status polling.
     * Does NOT write a video_access_log row.
     */
    @Transactional(readOnly = true)
    public boolean isSubscriptionActive(String mobile, Long portalId) {
        return findActiveSub(mobile, portalId).isPresent();
    }

    @Transactional(readOnly = true)
    public Optional<Subscription> getActiveSubscription(String mobile, Long portalId) {
        return findActiveSub(mobile, portalId);
    }

    // ── Subscription Detail (API 6) ───────────────────────────

    /**
     * Returns full subscription detail for GET /api/subscription/{mobile}.
     */
    @Transactional(readOnly = true)
    public SubscriptionDetailResponse getSubscriptionDetail(String mobile, Long portalId) {
        Optional<Subscription> subOpt = findActiveSub(mobile, portalId);

        if (subOpt.isEmpty()) {
            return SubscriptionDetailResponse.builder()
                    .mobile(mobile)
                    .status("NONE")
                    .message("No active subscription found.")
                    .build();
        }

        Subscription sub = subOpt.get();

        String mandateStatus = null;
        String umn = null;
        if (sub.getMandateId() != null) {
            Optional<Mandate> mandateOpt = mandateRepository.findById(sub.getMandateId());
            mandateStatus = mandateOpt.map(Mandate::getMandateStatus).orElse(null);
            umn           = mandateOpt.map(Mandate::getUmn).orElse(null);
        }

        String planName = planRepository
                .findByPortalIdAndPlanCodeAndActiveTrue(portalId, sub.getPlanCode())
                .map(Plan::getPlanName)
                .orElse(sub.getPlanCode());

        return SubscriptionDetailResponse.builder()
                .mobile(mobile)
                .status(sub.getStatus())
                .planCode(sub.getPlanCode())
                .planName(planName)
                .amount(sub.getAmount().toPlainString())
                .startDate(DateUtil.toIsoDate(sub.getStartDate()))
                .endDate(DateUtil.toIsoDate(sub.getEndDate()))
                .mandateStatus(mandateStatus)
                .umn(umn)
                .build();
    }

    // ── Private Helper ────────────────────────────────────────

    private Optional<Subscription> findActiveSub(String mobile, Long portalId) {
        return subscriptionRepository
                .findTopByMobileAndPortalIdAndStatusOrderByEndDateDesc(
                        mobile, portalId, SubscriptionStatus.ACTIVE.name())
                .filter(sub -> !sub.getEndDate().isBefore(LocalDate.now()));
    }
}
