package com.eyoga.payment.dto.icici;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

/**
 * Response from ICICI UPI Mandate QR / Intent API.
 * Field names exactly match ICICI API spec (Version 04.2024).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class IciciMandateQrResponse {

    @JsonProperty("ActCode")
    private Integer actCode;             // Response Code (0 = success)

    @JsonProperty("merchantId")
    private String merchantId;

    @JsonProperty("subMerchantId")
    private String subMerchantId;

    @JsonProperty("terminalId")
    private String terminalId;           // MCC

    @JsonProperty("success")
    private String success;             // "true"/"false" as string

    @JsonProperty("message")
    private String message;              // Response Code Description

    @JsonProperty("merchantTranId")
    private String merchantTranId;

    @JsonProperty("Amount")
    private String amount;

    @JsonProperty("refId")
    private String refId;                // Value for tr field in QR string

    @JsonProperty("SignedQRData")
    private String signedQRData;         // Full UPI QR/intent string
}
