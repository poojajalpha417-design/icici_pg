package com.eyoga.payment.service;

import com.eyoga.payment.dto.icici.IciciCallbackRequest;
import com.eyoga.payment.dto.icici.IciciMandateQrResponse;
import com.eyoga.payment.dto.icici.IciciStatusResponse;
import com.eyoga.payment.dto.request.InitiatePaymentRequest;
import com.eyoga.payment.dto.response.InitiatePaymentResponse;
import com.eyoga.payment.dto.response.PaymentStatusResponse;
import com.eyoga.payment.entity.*;
import com.eyoga.payment.enums.MandateStatus;
import com.eyoga.payment.enums.PaymentStatus;
import com.eyoga.payment.exception.BadRequestException;
import com.eyoga.payment.exception.ResourceNotFoundException;
import com.eyoga.payment.repository.*;
import com.eyoga.payment.util.DateUtil;
import com.eyoga.payment.util.IdGenerator;
import com.eyoga.payment.util.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PortalRepository portalRepository;
    private final PlanRepository planRepository;
    private final PaymentTransactionRepository transactionRepository;
    private final MandateRepository mandateRepository;
    private final CallbackLogRepository callbackLogRepository;
    private final SubscriptionService subscriptionService;
    private final IciciMandateService iciciMandateService;

    @Value("${eyoga.portal-id:1}")
    private Long defaultPortalId;

    @Value("${eyoga.icici.status-poll-enabled:true}")
    private boolean statusPollEnabled;

    // ── Initiate Payment ─────────────────────────────────────

    @Transactional
    public InitiatePaymentResponse initiatePayment(InitiatePaymentRequest req) {
        Portal portal = portalRepository.findByIdAndActiveTrue(req.getPortalId())
                .orElseThrow(() -> new ResourceNotFoundException("Portal not found: " + req.getPortalId()));

        Plan plan = planRepository
                .findByPortalIdAndPlanCodeAndActiveTrue(req.getPortalId(), req.getPlanCode().toUpperCase())
                .orElseThrow(() -> new BadRequestException("Invalid plan code: " + req.getPlanCode()));

        String merchantTranId = IdGenerator.generateMerchantTranId();
        String billNumber     = IdGenerator.generateBillNumber();

        PaymentTransaction txn = PaymentTransaction.builder()
                .portalId(req.getPortalId())
                .mobile(req.getMobile())
                .clickId(req.getClickId())
                .merchantTranId(merchantTranId)
                .billNumber(billNumber)
                .planCode(plan.getPlanCode())
                .amount(plan.getAmount())
                .status(PaymentStatus.INITIATED.name())
                .build();

        IciciMandateQrResponse iciciResponse;
        try {
            txn.setRawRequestJson(JsonUtil.toJson(buildIciciRequestPreview(merchantTranId, plan, req.getMobile())));
            txn = transactionRepository.save(txn);

            iciciResponse = iciciMandateService.initiateMandateQr(merchantTranId, billNumber, req.getMobile(), plan);

            // Map response fields per spec: ActCode=0 means success, SignedQRData is the QR string
            String actCodeStr = iciciResponse.getActCode() != null ? iciciResponse.getActCode().toString() : null;
            txn.setRawResponseJson(JsonUtil.toJson(iciciResponse));
            txn.setIciciRefId(iciciResponse.getRefId());
            txn.setSignedQrData(iciciResponse.getSignedQRData());
            txn.setResponseCode(actCodeStr);
            txn.setResponseMessage(iciciResponse.getMessage());

            // ActCode 0 = success per spec
            boolean iciciSuccess = "true".equalsIgnoreCase(iciciResponse.getSuccess())
                    || (iciciResponse.getActCode() != null && iciciResponse.getActCode() == 0);

            txn.setStatus(iciciSuccess ? PaymentStatus.PENDING.name() : PaymentStatus.FAILED.name());
            txn = transactionRepository.save(txn);

            if (!iciciSuccess) {
                log.warn("ICICI mandate initiation failed: actCode={}, msg={}",
                        iciciResponse.getActCode(), iciciResponse.getMessage());
                return InitiatePaymentResponse.builder()
                        .success(false)
                        .message("Payment initiation failed: " + iciciResponse.getMessage())
                        .merchantTranId(merchantTranId)
                        .status(PaymentStatus.FAILED.name())
                        .planCode(plan.getPlanCode())
                        .amount(plan.getAmount())
                        .mobile(req.getMobile())
                        .build();
            }

        } catch (Exception e) {
            log.error("ICICI call failed for merchantTranId={}: {}", merchantTranId, e.getMessage(), e);
            txn.setStatus(PaymentStatus.FAILED.name());
            txn.setResponseMessage(e.getMessage());
            transactionRepository.save(txn);
            return InitiatePaymentResponse.builder()
                    .success(false)
                    .message("Payment gateway error. Please try again.")
                    .merchantTranId(merchantTranId)
                    .status(PaymentStatus.FAILED.name())
                    .planCode(plan.getPlanCode())
                    .amount(plan.getAmount())
                    .mobile(req.getMobile())
                    .build();
        }

        Mandate mandate = Mandate.builder()
                .paymentTransactionId(txn.getId())
                .mobile(req.getMobile())
                .merchantTranId(merchantTranId)
                .umn(null) // UMN comes in callback, not in MandateQR response
                .mandateStatus(MandateStatus.PENDING.name())
                .frequencyCode(plan.getFrequencyCode())
                .debitRule("ON_DEMAND")
                .validityStartDate(LocalDate.now())
                .validityEndDate(LocalDate.now().plusYears(1))
                .autoExecute(false)
                .revokable(true)
                .blockFund(false)
                .retryCount(0)
                .build();
        mandateRepository.save(mandate);

        // SignedQRData is the full upi://mandate?... string — used for both QR display and intent deep-link
        String signedQR = iciciResponse.getSignedQRData();

        return InitiatePaymentResponse.builder()
                .success(true)
                .message("Mandate initiated successfully")
                .merchantTranId(merchantTranId)
                .refId(iciciResponse.getRefId())
                .upiIntent(signedQR)
                .qrString(signedQR)
                .status(PaymentStatus.PENDING.name())
                .planCode(plan.getPlanCode())
                .amount(plan.getAmount())
                .mobile(req.getMobile())
                .build();
    }

    // ── Callback Processing ───────────────────────────────────

    @Transactional
    public void processCallback(IciciCallbackRequest callback, String rawPayload) {
        // Log raw callback — field names per spec: BankRRN, TxnStatus, UMN, ResponseCode, RespCodeDescription
        CallbackLog callbackLog = CallbackLog.builder()
                .merchantTranId(callback.getMerchantTranId())
                .txnStatus(callback.getTxnStatus())
                .umn(callback.getUmn())
                .bankRrn(callback.getBankRRN())
                .responseCode(callback.getResponseCode())
                .responseDescription(callback.getRespCodeDescription())
                .rawPayload(rawPayload)
                .build();
        callbackLogRepository.save(callbackLog);

        if (callback.getMerchantTranId() == null) {
            log.warn("Callback received with null merchantTranId — logged only");
            return;
        }

        Optional<PaymentTransaction> txnOpt = transactionRepository
                .findByMerchantTranId(callback.getMerchantTranId());

        if (txnOpt.isEmpty()) {
            log.warn("No transaction found for merchantTranId={}", callback.getMerchantTranId());
            return;
        }

        PaymentTransaction txn = txnOpt.get();

        if (PaymentStatus.SUCCESS.name().equals(txn.getStatus())
                || PaymentStatus.FAILED.name().equals(txn.getStatus())) {
            log.info("Callback already processed for merchantTranId={} — skipping", callback.getMerchantTranId());
            return;
        }

        // TxnStatus values per spec: SUCCESS/ExecuteFAIL for financial; CREATE-SUCCESS/CREATE-FAIL for non-financial
        boolean isSuccess = "SUCCESS".equalsIgnoreCase(callback.getTxnStatus())
                || "CREATE-SUCCESS".equalsIgnoreCase(callback.getTxnStatus());

        txn.setStatus(isSuccess ? PaymentStatus.SUCCESS.name() : PaymentStatus.FAILED.name());
        txn.setPayerVa(callback.getPayerVA());
        txn.setPayerName(callback.getPayerName());
        txn.setPayerMobile(callback.getPayerMobile());
        txn.setBankRrn(callback.getBankRRN());
        txn.setResponseCode(callback.getResponseCode());
        txn.setResponseMessage(callback.getRespCodeDescription());
        transactionRepository.save(txn);

        Optional<Mandate> mandateOpt = mandateRepository.findByMerchantTranId(callback.getMerchantTranId());
        if (mandateOpt.isPresent()) {
            Mandate mandate = mandateOpt.get();
            mandate.setUmn(callback.getUmn());
            mandate.setMandateStatus(isSuccess ? MandateStatus.CREATED.name() : MandateStatus.FAILED.name());
            mandateRepository.save(mandate);

            if (isSuccess) {
                subscriptionService.activateSubscription(txn, mandate, txn.getPortalId());
            }
        } else {
            log.warn("No mandate found for merchantTranId={}", callback.getMerchantTranId());
        }

        log.info("Callback processed: merchantTranId={}, status={}", callback.getMerchantTranId(), txn.getStatus());
    }

    // ── Payment Status ────────────────────────────────────────

    @Transactional
    public PaymentStatusResponse getPaymentStatus(String merchantTranId) {
        PaymentTransaction txn = transactionRepository.findByMerchantTranId(merchantTranId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + merchantTranId));

        if (PaymentStatus.PENDING.name().equals(txn.getStatus()) && statusPollEnabled) {
            try {
                IciciStatusResponse iciciStatus = iciciMandateService.fetchTransactionStatus(merchantTranId);
                if (iciciStatus != null && iciciStatus.getStatus() != null) {
                    // status field per spec: SUCCESS/FAIL/INITIATED/PENDING/CREATE-SUCCESS etc.
                    boolean isFinal = "SUCCESS".equalsIgnoreCase(iciciStatus.getStatus())
                            || "CREATE-SUCCESS".equalsIgnoreCase(iciciStatus.getStatus())
                            || iciciStatus.getStatus().toUpperCase().contains("FAIL");
                    if (isFinal) {
                        IciciCallbackRequest syntheticCallback = new IciciCallbackRequest();
                        syntheticCallback.setMerchantTranId(merchantTranId);
                        syntheticCallback.setTxnStatus(iciciStatus.getStatus());
                        syntheticCallback.setUmn(iciciStatus.getUmn());
                        syntheticCallback.setBankRRN(iciciStatus.getOriginalBankRRN());
                        syntheticCallback.setPayerVA(iciciStatus.getPayerVA());
                        syntheticCallback.setResponseCode(iciciStatus.getResponse());
                        syntheticCallback.setRespCodeDescription(iciciStatus.getRespCodeDescription());
                        processCallback(syntheticCallback, JsonUtil.toJson(iciciStatus));
                        txn = transactionRepository.findByMerchantTranId(merchantTranId).orElse(txn);
                    }
                }
            } catch (Exception e) {
                log.warn("ICICI status poll failed for {}: {}", merchantTranId, e.getMessage());
            }
        }

        Optional<Mandate> mandateOpt = mandateRepository.findByMerchantTranId(merchantTranId);
        String umn = mandateOpt.map(Mandate::getUmn).orElse(null);

        Optional<Subscription> activeSub = subscriptionService.getActiveSubscription(
                txn.getMobile(), txn.getPortalId());
        boolean subscriptionActive = activeSub.isPresent();
        String endDate = activeSub.map(sub -> DateUtil.toIsoDate(sub.getEndDate())).orElse(null);

        return PaymentStatusResponse.builder()
                .success(true)
                .merchantTranId(merchantTranId)
                .status(txn.getStatus())
                .umn(umn)
                .planCode(txn.getPlanCode())
                .mobile(txn.getMobile())
                .subscriptionActive(subscriptionActive)
                .subscriptionEndDate(endDate)
                .build();
    }

    // ── Helpers ───────────────────────────────────────────────

    private Object buildIciciRequestPreview(String merchantTranId, Plan plan, String mobile) {
        return java.util.Map.of(
                "merchantTranId", merchantTranId,
                "planCode", plan.getPlanCode(),
                "amount", plan.getAmount(),
                "frequency", plan.getFrequencyCode(),
                "mobile", mobile
        );
    }
}
