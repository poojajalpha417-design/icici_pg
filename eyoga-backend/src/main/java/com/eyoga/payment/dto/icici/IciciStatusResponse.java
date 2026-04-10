package com.eyoga.payment.dto.icici;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

/**
 * Response from ICICI Transaction Status APIs.
 * Covers both /TransactionStatus and /TransactionStatusByCriteria.
 * Field names exactly match ICICI API spec (Version 04.2024).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class IciciStatusResponse {

    @JsonProperty("response")
    private String response;             // "0" = success

    @JsonProperty("merchantId")
    private String merchantId;

    @JsonProperty("subMerchantId")
    private String subMerchantId;

    @JsonProperty("terminalId")
    private String terminalId;

    @JsonProperty("OriginalBankRRN")
    private String originalBankRRN;

    @JsonProperty("merchantTranId")
    private String merchantTranId;

    @JsonProperty("Amount")
    private String amount;

    @JsonProperty("payerVA")
    private String payerVA;

    @JsonProperty("success")
    private String success;              // "true" / "false"

    @JsonProperty("message")
    private String message;

    @JsonProperty("status")
    private String status;               // SUCCESS/FAIL/INITIATED/PENDING/CREATE-SUCCESS etc.

    @JsonProperty("TxnInitDate")
    private String txnInitDate;

    @JsonProperty("TxnCompletionDate")
    private String txnCompletionDate;

    @JsonProperty("UMN")
    private String umn;

    @JsonProperty("respCodeDescription")
    private String respCodeDescription;  // Optional

    @JsonProperty("payerAccountType")
    private String payerAccountType;     // Optional

    @JsonProperty("sequenceNum")
    private String sequenceNum;          // Optional
}
