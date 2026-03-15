package com.fiscalbenefit.tax.domain.service;

import com.fiscalbenefit.tax.domain.model.*;
import com.fiscalbenefit.tax.domain.model.FiscalRule.RuleType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TaxOptimizerTest {

    private TaxOptimizer optimizer;
    private List<FiscalRule> rules;

    @BeforeEach
    void setUp() {
        optimizer = new TaxOptimizer();
        rules = List.of(
                new FiscalRule("IT-001", "Income Tax 30%", RuleType.INCOME_TAX,
                        new BigDecimal("0.30"), null, null),
                new FiscalRule("SE-001", "Student Exemption", RuleType.STUDENT_EXEMPTION,
                        BigDecimal.ZERO, new BigDecimal("15000"), null),
                new FiscalRule("WT-001", "Wealth Tax 1.5%", RuleType.WEALTH_TAX,
                        new BigDecimal("0.015"), new BigDecimal("800000"), new BigDecimal("50000")),
                new FiscalRule("IR-001", "Innovation Reduction 25%", RuleType.INNOVATION_REDUCTION,
                        new BigDecimal("0.25"), null, new BigDecimal("10000")),
                new FiscalRule("DD-001", "Dependent Deduction", RuleType.DEPENDENT_DEDUCTION,
                        new BigDecimal("1500"), null, new BigDecimal("6000"))
        );
    }

    @Test
    void baseTax_calculatesIncomeTaxCorrectly() {
        FinancialProfile profile = new FinancialProfile(
                "TX-001", new BigDecimal("60000"), BigDecimal.ZERO,
                false, false, "FR", 0);

        TaxScenario scenario = optimizer.optimize(profile, rules);

        assertEquals(new BigDecimal("18000.00"),
                scenario.getCurrentStrategy().totalTax().setScale(2));
        assertEquals("Standard", scenario.getCurrentStrategy().name());
    }

    @Test
    void studentExemption_reducesIncomeTax() {
        FinancialProfile profile = new FinancialProfile(
                "TX-002", new BigDecimal("40000"), BigDecimal.ZERO,
                true, false, "FR", 0);

        TaxScenario scenario = optimizer.optimize(profile, rules);

        // Student: (40000 - 15000) * 0.30 = 7500
        TaxStrategy studentStrategy = findStrategy(scenario, "Student Exemption");
        assertNotNull(studentStrategy);
        assertEquals(new BigDecimal("7500.00"), studentStrategy.totalTax().setScale(2));

        // Standard: 40000 * 0.30 = 12000
        assertEquals(new BigDecimal("12000.00"),
                scenario.getCurrentStrategy().totalTax().setScale(2));

        // Optimized should pick student (7500 < 12000)
        assertEquals("Student Exemption", scenario.getOptimizedStrategy().name());
    }

    @Test
    void wealthTax_appliedAboveThreshold() {
        FinancialProfile profile = new FinancialProfile(
                "TX-003", new BigDecimal("100000"), new BigDecimal("1000000"),
                false, false, "FR", 0);

        TaxScenario scenario = optimizer.optimize(profile, rules);

        // Base: 100000 * 0.30 = 30000 income + (1000000 - 800000) * 0.015 = 3000 wealth = 33000
        assertEquals(new BigDecimal("33000.00"),
                scenario.getCurrentStrategy().totalTax().setScale(2));
    }

    @Test
    void innovationReduction_reducesIncomeTax() {
        FinancialProfile profile = new FinancialProfile(
                "TX-004", new BigDecimal("80000"), BigDecimal.ZERO,
                false, true, "FR", 0);

        TaxScenario scenario = optimizer.optimize(profile, rules);

        // Standard: 80000 * 0.30 = 24000
        // Innovation: 24000 - min(24000 * 0.25, 10000) = 24000 - 6000 = 18000
        TaxStrategy innovationStrategy = findStrategy(scenario, "Innovation Company Reduction");
        assertNotNull(innovationStrategy);
        assertEquals(new BigDecimal("18000.00"), innovationStrategy.totalTax().setScale(2));
    }

    @Test
    void innovationReduction_cappedAtMaxBenefit() {
        FinancialProfile profile = new FinancialProfile(
                "TX-005", new BigDecimal("200000"), BigDecimal.ZERO,
                false, true, "FR", 0);

        TaxScenario scenario = optimizer.optimize(profile, rules);

        // Standard: 200000 * 0.30 = 60000
        // Innovation: 60000 - min(60000 * 0.25 = 15000, 10000) = 60000 - 10000 = 50000
        TaxStrategy innovationStrategy = findStrategy(scenario, "Innovation Company Reduction");
        assertNotNull(innovationStrategy);
        assertEquals(new BigDecimal("50000.00"), innovationStrategy.totalTax().setScale(2));
    }

    @Test
    void combinedStrategy_studentAndInnovation() {
        FinancialProfile profile = new FinancialProfile(
                "TX-006", new BigDecimal("60000"), BigDecimal.ZERO,
                true, true, "FR", 0);

        TaxScenario scenario = optimizer.optimize(profile, rules);

        // Combined: (60000 - 15000) * 0.30 = 13500 income tax
        //           13500 * 0.25 = 3375 reduction (< 10000 cap)
        //           13500 - 3375 = 10125
        TaxStrategy combinedStrategy = findStrategy(scenario, "Combined Student + Innovation");
        assertNotNull(combinedStrategy);
        assertEquals(new BigDecimal("10125.00"), combinedStrategy.totalTax().setScale(2));
    }

    @Test
    void dependentDeduction_reducesBaseTax() {
        FinancialProfile profile = new FinancialProfile(
                "TX-007", new BigDecimal("60000"), BigDecimal.ZERO,
                false, false, "FR", 3);

        TaxScenario scenario = optimizer.optimize(profile, rules);

        // Standard: 60000 * 0.30 = 18000 - min(1500 * 3, 6000) = 18000 - 4500 = 13500
        assertEquals(new BigDecimal("13500.00"),
                scenario.getCurrentStrategy().totalTax().setScale(2));
    }

    @Test
    void dependentDeduction_cappedAtMaxBenefit() {
        FinancialProfile profile = new FinancialProfile(
                "TX-008", new BigDecimal("60000"), BigDecimal.ZERO,
                false, false, "FR", 5);

        TaxScenario scenario = optimizer.optimize(profile, rules);

        // Standard: 60000 * 0.30 = 18000 - min(1500 * 5 = 7500, 6000) = 18000 - 6000 = 12000
        assertEquals(new BigDecimal("12000.00"),
                scenario.getCurrentStrategy().totalTax().setScale(2));
    }

    @Test
    void optimizedStrategy_isTheCheapest() {
        FinancialProfile profile = new FinancialProfile(
                "TX-009", new BigDecimal("60000"), BigDecimal.ZERO,
                true, true, "FR", 0);

        TaxScenario scenario = optimizer.optimize(profile, rules);

        BigDecimal optimizedTax = scenario.getOptimizedStrategy().totalTax();
        for (TaxStrategy alt : scenario.getAlternativeStrategies()) {
            assertTrue(optimizedTax.compareTo(alt.totalTax()) <= 0,
                    "Optimized strategy should have lowest tax. " +
                    optimizedTax + " vs " + alt.name() + "=" + alt.totalTax());
        }
    }

    @Test
    void totalSavings_isPositiveWhenOptimizationHelps() {
        FinancialProfile profile = new FinancialProfile(
                "TX-010", new BigDecimal("60000"), BigDecimal.ZERO,
                true, true, "FR", 0);

        TaxScenario scenario = optimizer.optimize(profile, rules);

        assertTrue(scenario.totalSavings().signum() > 0,
                "Total savings should be positive when optimization reduces tax");
    }

    @Test
    void zeroIncome_producesZeroTax() {
        FinancialProfile profile = new FinancialProfile(
                "TX-011", BigDecimal.ZERO, BigDecimal.ZERO,
                false, false, "FR", 0);

        TaxScenario scenario = optimizer.optimize(profile, rules);

        assertEquals(0, scenario.getCurrentStrategy().totalTax().signum());
    }

    @Test
    void missingIncomeTaxRule_throwsException() {
        List<FiscalRule> incompleteRules = List.of(
                new FiscalRule("SE-001", "Student Exemption", RuleType.STUDENT_EXEMPTION,
                        BigDecimal.ZERO, new BigDecimal("15000"), null)
        );

        FinancialProfile profile = new FinancialProfile(
                "TX-012", new BigDecimal("50000"), BigDecimal.ZERO,
                false, false, "FR", 0);

        assertThrows(IllegalStateException.class, () -> optimizer.optimize(profile, incompleteRules));
    }

    private TaxStrategy findStrategy(TaxScenario scenario, String name) {
        if (scenario.getOptimizedStrategy().name().equals(name)) {
            return scenario.getOptimizedStrategy();
        }
        if (scenario.getCurrentStrategy().name().equals(name)) {
            return scenario.getCurrentStrategy();
        }
        return scenario.getAlternativeStrategies().stream()
                .filter(s -> s.name().equals(name))
                .findFirst()
                .orElse(null);
    }
}
