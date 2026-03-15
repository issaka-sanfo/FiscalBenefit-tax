package com.fiscalbenefit.tax.domain.model;

import java.math.BigDecimal;
import java.util.List;

public record TaxStrategy(
        String name,
        String description,
        BigDecimal totalTax,
        BigDecimal effectiveRate,
        List<TaxBreakdown> breakdowns
) {
    public BigDecimal savingsComparedTo(TaxStrategy other) {
        return other.totalTax().subtract(this.totalTax());
    }
}
