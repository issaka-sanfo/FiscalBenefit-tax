package com.fiscalbenefit.tax.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

public record FiscalRule(
        String ruleCode,
        String description,
        RuleType type,
        BigDecimal rate,
        BigDecimal threshold,
        BigDecimal maxBenefit
) {
    public enum RuleType {
        INCOME_TAX,
        STUDENT_EXEMPTION,
        WEALTH_TAX,
        INNOVATION_REDUCTION,
        DEPENDENT_DEDUCTION
    }

    public FiscalRule {
        Objects.requireNonNull(ruleCode, "ruleCode must not be null");
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(rate, "rate must not be null");
    }
}
