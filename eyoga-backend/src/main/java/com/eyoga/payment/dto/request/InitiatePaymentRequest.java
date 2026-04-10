package com.eyoga.payment.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class InitiatePaymentRequest {

    @NotNull(message = "portalId is required")
    private Long portalId;

    @NotBlank(message = "mobile is required")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Enter a valid 10-digit Indian mobile number")
    private String mobile;

    @NotBlank(message = "planCode is required")
    private String planCode;

    private String clickId;

    private String videoId;
}
