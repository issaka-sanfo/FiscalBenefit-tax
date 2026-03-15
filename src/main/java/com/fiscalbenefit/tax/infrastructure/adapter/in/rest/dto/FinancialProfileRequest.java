package com.fiscalbenefit.tax.infrastructure.adapter.in.rest.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record FinancialProfileRequest(
        @NotBlank String taxpayerId,
        @NotNull @PositiveOrZero BigDecimal annualIncome,
        @NotNull @PositiveOrZero BigDecimal totalAssets,
        boolean isStudent,
        boolean worksForInnovationCompany,
        @NotBlank String taxResidenceCountry,
        @Min(0) int dependents
) {
}
