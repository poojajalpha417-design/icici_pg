package com.eyoga.payment.dto.icici;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

/**
 * Request for ICICI Transaction Status APIs.
 * Covers both:
 *   - /TransactionStatus       (uses merchantTranId only)
 *   - /TransactionStatusByCriteria (uses transactionType + one of merchantTranId/BankRRN/refID/UMN)
 * Field names exactly match ICICI API spec (Version 04.2024).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class IciciStatusRequest {

    @JsonProperty("merchantId")
    private String merchantId;           // Y

    @JsonProperty("subMerchantId")
    private String subMerchantId;        // Y

    @JsonProperty("terminalId")
    private String terminalId;           // Y

    @JsonProperty("merchantTranId")
    private String merchantTranId;       // Y for TransactionStatus; C for ByCriteria

    @JsonProperty("transactionType")
    private String transactionType;      // Y for ByCriteria: M/N/C/P/Q/U

    @JsonProperty("transactionDate")
    private String transactionDate;      // C for ByCriteria

    @JsonProperty("BankRRN")
    private String bankRRN;              // C for ByCriteria

    @JsonProperty("refID")
    private String refID;                // C for ByCriteria

    @JsonProperty("UMN")
    private String umn;                  // C for ByCriteria
}
