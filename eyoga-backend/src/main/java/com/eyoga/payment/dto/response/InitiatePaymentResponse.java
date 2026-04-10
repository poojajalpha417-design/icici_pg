package com.eyoga.payment.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class InitiatePaymentResponse {

    private boolean success;
    private String message;
    private String merchantTranId;
    private String refId;
    private String upiIntent;
    private String qrString;
    private String status;
    private String planCode;
    private BigDecimal amount;
    private String mobile;
}
