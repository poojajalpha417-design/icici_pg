package com.eyoga.payment.dto.icici;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.*;

/**
 * Request body for ICICI UPI Mandate QR API.
 * Field names and order match the exact working payload confirmed by ICICI team.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
    "amount", "amountLimit", "autoExecute", "billNumber", "blockfund",
    "debitDay", "debitRule", "frequency", "merchantId", "merchantName",
    "merchantTranId", "purpose", "remark", "requestType", "revokable",
    "subMerchantId", "subMerchantName", "terminalId",
    "validityEndDate", "validityStartDate",
    "ValidatePayerAccFlag", "merchantVPA", "mobileNumber"
})
public class IciciMandateQrRequest {

    @JsonProperty("amount")
    private String amount;               // "10.00"

    @JsonProperty("amountLimit")
    private String amountLimit;          // "F" = Fixed

    @JsonProperty("autoExecute")
    private String autoExecute;          // "N"

    @JsonProperty("billNumber")
    private String billNumber;

    @JsonProperty("blockfund")
    private String blockfund;            // "N"

    @JsonProperty("debitDay")
    private String debitDay;             // "NA" for AS frequency

    @JsonProperty("debitRule")
    private String debitRule;            // "NA" for AS frequency

    @JsonProperty("frequency")
    private String frequency;            // "AS"

    @JsonProperty("merchantId")
    private String merchantId;

    @JsonProperty("merchantName")
    private String merchantName;

    @JsonProperty("merchantTranId")
    private String merchantTranId;

    @JsonProperty("purpose")
    private String purpose;              // "RECURRING"

    @JsonProperty("remark")
    private String remark;               // "Mandate Request"

    @JsonProperty("requestType")
    private String requestType;          // "C" = Create

    @JsonProperty("revokable")
    private String revokable;            // "Y"

    @JsonProperty("subMerchantId")
    private String subMerchantId;

    @JsonProperty("subMerchantName")
    private String subMerchantName;

    @JsonProperty("terminalId")
    private String terminalId;

    @JsonProperty("validityEndDate")
    private String validityEndDate;      // DD/MM/YYYY

    @JsonProperty("validityStartDate")
    private String validityStartDate;    // DD/MM/YYYY

    @JsonProperty("ValidatePayerAccFlag")
    private String ValidatePayerAccFlag; // "N"

    @JsonProperty("merchantVPA")
    private String merchantVPA;

    @JsonProperty("mobileNumber")
    private String mobileNumber;
}
