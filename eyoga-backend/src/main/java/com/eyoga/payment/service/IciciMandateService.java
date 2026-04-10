package com.eyoga.payment.service;

import com.eyoga.payment.client.IciciApiClient;
import com.eyoga.payment.dto.icici.*;
import com.eyoga.payment.entity.Plan;
import com.eyoga.payment.util.DateUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Slf4j
@Service
@RequiredArgsConstructor
public class IciciMandateService {

    private final IciciApiClient iciciApiClient;

    @Value("${eyoga.icici.merchant-id}")
    private String merchantId;

    @Value("${eyoga.icici.sub-merchant-id}")
    private String subMerchantId;

    @Value("${eyoga.icici.terminal-id}")
    private String terminalId;

    @Value("${eyoga.icici.merchant-name}")
    private String merchantName;

    @Value("${eyoga.icici.sub-merchant-name}")
    private String subMerchantName;

    @Value("${eyoga.icici.vpa}")
    private String merchantVPA;

    /**
     * Builds ICICI MandateQR request matching the exact working payload confirmed by ICICI team:
     * frequency=AS, debitDay=NA, debitRule=NA for all plans.
     */
    public IciciMandateQrResponse initiateMandateQr(
            String merchantTranId,
            String billNumber,
            String mobile,
            Plan plan) {

        LocalDate startDate = LocalDate.now();
        LocalDate endDate   = startDate.plusYears(1);

        IciciMandateQrRequest request = IciciMandateQrRequest.builder()
                .amount(plan.getAmount().toPlainString())
                .amountLimit("F")
                .autoExecute("N")
                .billNumber(billNumber)
                .blockfund("N")
                .debitDay("NA")
                .debitRule("NA")
                .frequency("AS")
                .merchantId(merchantId)
                .merchantName(merchantName)
                .merchantTranId(merchantTranId)
                .purpose("RECURRING")
                .remark("Mandate Request")
                .requestType("C")
                .revokable("Y")
                .subMerchantId(subMerchantId)
                .subMerchantName(subMerchantName)
                .terminalId(terminalId)
                .validityEndDate(DateUtil.toIciciDate(endDate))
                .validityStartDate(DateUtil.toIciciDate(startDate))
                .ValidatePayerAccFlag("N")
                .merchantVPA(merchantVPA)
                .mobileNumber(mobile)
                .build();

        log.info("ICICI MandateQR → merchantTranId={}, amount={}", merchantTranId, plan.getAmount());

        return iciciApiClient.createMandateQr(request);
    }

    public IciciStatusResponse fetchTransactionStatus(String merchantTranId) {
        IciciStatusRequest request = IciciStatusRequest.builder()
                .merchantId(merchantId)
                .subMerchantId(subMerchantId)
                .terminalId(terminalId)
                .merchantTranId(merchantTranId)
                .build();

        return iciciApiClient.getTransactionStatus(request);
    }
}
