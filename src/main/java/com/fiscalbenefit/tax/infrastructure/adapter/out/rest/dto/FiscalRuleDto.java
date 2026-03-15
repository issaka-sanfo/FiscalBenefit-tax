package com.fiscalbenefit.tax.infrastructure.adapter.out.rest.dto;

import java.math.BigDecimal;

public record FiscalRuleDto(
        String ruleCode,
        String description,
        String type,
        BigDecimal rate,
        BigDecimal threshold,
        BigDecimal maxBenefit
) {
}
