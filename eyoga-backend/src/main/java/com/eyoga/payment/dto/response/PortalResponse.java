package com.eyoga.payment.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.math.BigDecimal;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PortalResponse {

    private Long portalId;
    private String portalName;
    private String pgName;
    private String packType;
    private BigDecimal price;
    private String successUrl;
    private String failUrl;
    private String currencyCode;
    private String currencyNum;

    /** JSON string of plan code → amount, e.g. {"WEEKLY":"79","MONTHLY":"145"} */
    private String multiplePackTypeJson;

    private String portalSuccessUrl;
    private String portalFailUrl;
    private boolean mandate;
    private String dsp;
    private String dspUrl;
    private String logo;
    private String banner;

    /** Parsed map of plan code → amount string */
    private Map<String, String> multiplePackType;
}
