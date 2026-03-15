package com.fiscalbenefit.tax.domain.model;

import java.math.BigDecimal;

public record TaxBreakdown(
        String label,
        BigDecimal amount,
        String appliedRuleCode
) {
}
