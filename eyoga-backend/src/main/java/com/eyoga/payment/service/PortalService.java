package com.eyoga.payment.service;

import com.eyoga.payment.dto.response.PortalResponse;
import com.eyoga.payment.entity.Plan;
import com.eyoga.payment.entity.Portal;
import com.eyoga.payment.exception.ResourceNotFoundException;
import com.eyoga.payment.repository.PlanRepository;
import com.eyoga.payment.repository.PortalRepository;
import com.eyoga.payment.util.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class PortalService {

    private final PortalRepository portalRepository;
    private final PlanRepository planRepository;

    public PortalResponse getPortalConfig(Long portalId, String clickId) {
        Portal portal = portalRepository.findByIdAndActiveTrue(portalId)
                .orElseThrow(() -> new ResourceNotFoundException("Portal not found: " + portalId));

        List<Plan> plans = planRepository.findByPortalIdAndActiveTrue(portalId);
        if (plans.isEmpty()) {
            throw new ResourceNotFoundException("No active plans found for portal: " + portalId);
        }

        // Build plan map: { "WEEKLY": "79", "MONTHLY": "145" }
        Map<String, String> planMap = new LinkedHashMap<>();
        for (Plan plan : plans) {
            planMap.put(plan.getPlanCode(), plan.getAmount().stripTrailingZeros().toPlainString());
        }

        // Default price = first plan's amount
        BigDecimal defaultPrice = plans.get(0).getAmount();

        String dspUrlWithClick = portal.getDspUrl() != null
                ? portal.getDspUrl() + (clickId != null ? clickId : "")
                : null;

        return PortalResponse.builder()
                .portalId(portal.getId())
                .portalName(portal.getPortalName())
                .pgName(portal.getPgName())
                .packType("")
                .price(defaultPrice)
                .successUrl(portal.getSuccessUrl())
                .failUrl(portal.getFailUrl())
                .currencyCode(portal.getCurrencyCode())
                .currencyNum(portal.getCurrencyNum())
                .multiplePackTypeJson(JsonUtil.toJson(planMap))
                .portalSuccessUrl(portal.getPortalSuccessUrl())
                .portalFailUrl(portal.getPortalFailUrl())
                .mandate(portal.isMandate())
                .dsp(portal.getDsp())
                .dspUrl(dspUrlWithClick)
                .logo(portal.getLogo())
                .banner(portal.getBanner())
                .multiplePackType(planMap)
                .build();
    }
}
