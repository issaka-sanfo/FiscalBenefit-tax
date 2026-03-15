package com.fiscalbenefit.tax.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

public record FinancialProfile(
        String taxpayerId,
        BigDecimal annualIncome,
        BigDecimal totalAssets,
        boolean isStudent,
        boolean worksForInnovationCompany,
        String taxResidenceCountry,
        int dependents
) {
    public FinancialProfile {
        Objects.requireNonNull(taxpayerId, "taxpayerId must not be null");
        Objects.requireNonNull(annualIncome, "annualIncome must not be null");
        Objects.requireNonNull(totalAssets, "totalAssets must not be null");
        Objects.requireNonNull(taxResidenceCountry, "taxResidenceCountry must not be null");
        if (annualIncome.signum() < 0) {
            throw new IllegalArgumentException("annualIncome must not be negative");
        }
        if (totalAssets.signum() < 0) {
            throw new IllegalArgumentException("totalAssets must not be negative");
        }
        if (dependents < 0) {
            throw new IllegalArgumentException("dependents must not be negative");
        }
    }
}
