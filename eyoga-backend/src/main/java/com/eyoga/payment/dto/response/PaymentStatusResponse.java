package com.eyoga.payment.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PaymentStatusResponse {

    private boolean success;
    private String merchantTranId;
    private String status;
    private String umn;
    private String planCode;
    private String mobile;
    private boolean subscriptionActive;
    private String subscriptionEndDate;
    private String message;
}
