package com.eyoga.payment.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class VideoAccessResponse {

    private boolean allowed;
    private String message;
    private String subscriptionStatus;
    private String planCode;
    private String endDate;
}
