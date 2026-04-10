package com.eyoga.payment.dto.icici;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

/**
 * Incoming callback payload from ICICI after mandate creation / execution.
 * Field names exactly match ICICI API spec (Version 04.2024).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class IciciCallbackRequest {

    @JsonProperty("merchantId")
    private String merchantId;

    @JsonProperty("subMerchantId")
    private String subMerchantId;

    @JsonProperty("terminalId")
    private String terminalId;

    @JsonProperty("BankRRN")
    private String bankRRN;

    @JsonProperty("merchantTranId")
    private String merchantTranId;

    @JsonProperty("PayerName")
    private String payerName;

    @JsonProperty("PayerMobile")
    private String payerMobile;

    @JsonProperty("PayerVA")
    private String payerVA;

    @JsonProperty("PayerAmount")
    private String payerAmount;

    @JsonProperty("TxnStatus")
    private String txnStatus;            // SUCCESS/FAIL/CREATE-SUCCESS/CREATE-FAIL etc.

    @JsonProperty("TxnInitDate")
    private String txnInitDate;

    @JsonProperty("TxnCompletionDate")
    private String txnCompletionDate;

    @JsonProperty("UMN")
    private String umn;

    @JsonProperty("ResponseCode")
    private String responseCode;         // Optional (requires hybrid encryption)

    @JsonProperty("RespCodeDescription")
    private String respCodeDescription;  // Optional (requires hybrid encryption)

    @JsonProperty("PayeeVPA")
    private String payeeVPA;             // Optional (requires hybrid encryption)
}
