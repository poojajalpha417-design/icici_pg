package com.eyoga.payment.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SubscriptionDetailResponse {

    private String mobile;
    private String status;
    private String planCode;
    private String planName;
    private String amount;
    private String startDate;
    private String endDate;
    private String mandateStatus;
    private String umn;
    private String message;
}
