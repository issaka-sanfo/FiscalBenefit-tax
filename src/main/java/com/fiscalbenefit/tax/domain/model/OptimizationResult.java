package com.fiscalbenefit.tax.domain.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record OptimizationResult(
        UUID scenarioId,
        String taxpayerId,
        TaxStrategy currentStrategy,
        TaxStrategy optimizedStrategy,
        List<TaxStrategy> alternativeStrategies,
        BigDecimal totalSavings,
        BigDecimal savingsPercentage
) {
    public static OptimizationResult fromScenario(TaxScenario scenario) {
        BigDecimal savings = scenario.totalSavings();
        BigDecimal currentTax = scenario.getCurrentStrategy().totalTax();
        BigDecimal pct = currentTax.signum() == 0
                ? BigDecimal.ZERO
                : savings.multiply(BigDecimal.valueOf(100))
                         .divide(currentTax, 2, java.math.RoundingMode.HALF_UP);

        return new OptimizationResult(
                scenario.getId(),
                scenario.getProfile().taxpayerId(),
                scenario.getCurrentStrategy(),
                scenario.getOptimizedStrategy(),
                scenario.getAlternativeStrategies(),
                savings,
                pct
        );
    }
}
