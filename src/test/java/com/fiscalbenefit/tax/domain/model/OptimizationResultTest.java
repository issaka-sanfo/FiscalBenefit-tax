package com.fiscalbenefit.tax.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OptimizationResultTest {

    @Test
    void fromScenario_computesSavingsCorrectly() {
        FinancialProfile profile = new FinancialProfile(
                "TX-001", new BigDecimal("60000"), BigDecimal.ZERO,
                false, false, "FR", 0);
        TaxStrategy current = new TaxStrategy("Standard", "Base",
                new BigDecimal("18000"), new BigDecimal("0.3000"), List.of());
        TaxStrategy optimized = new TaxStrategy("Optimized", "Better",
                new BigDecimal("13500"), new BigDecimal("0.2250"), List.of());
        TaxScenario scenario = new TaxScenario(profile, current, optimized, List.of());

        OptimizationResult result = OptimizationResult.fromScenario(scenario);

        assertEquals(new BigDecimal("4500"), result.totalSavings());
        assertEquals(new BigDecimal("25.00"), result.savingsPercentage());
    }

    @Test
    void fromScenario_zeroCurrentTax_zeroPercentage() {
        FinancialProfile profile = new FinancialProfile(
                "TX-002", BigDecimal.ZERO, BigDecimal.ZERO,
                false, false, "FR", 0);
        TaxStrategy strategy = new TaxStrategy("Standard", "Base",
                BigDecimal.ZERO, BigDecimal.ZERO, List.of());
        TaxScenario scenario = new TaxScenario(profile, strategy, strategy, List.of());

        OptimizationResult result = OptimizationResult.fromScenario(scenario);

        assertEquals(BigDecimal.ZERO, result.totalSavings());
        assertEquals(BigDecimal.ZERO, result.savingsPercentage());
    }
}
