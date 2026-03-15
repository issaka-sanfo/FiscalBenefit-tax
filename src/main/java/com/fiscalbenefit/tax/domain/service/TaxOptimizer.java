package com.fiscalbenefit.tax.domain.service;

import com.fiscalbenefit.tax.domain.model.*;
import com.fiscalbenefit.tax.domain.model.FiscalRule.RuleType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TaxOptimizer {

    public TaxScenario optimize(FinancialProfile profile, List<FiscalRule> rules) {
        TaxStrategy currentStrategy = computeBaseTax(profile, rules);

        List<TaxStrategy> candidates = new ArrayList<>();
        candidates.add(currentStrategy);

        if (profile.isStudent()) {
            candidates.add(computeStudentExemption(profile, rules));
        }

        if (profile.totalAssets().compareTo(BigDecimal.ZERO) > 0) {
            candidates.add(computeWealthTaxStrategy(profile, rules));
        }

        if (profile.worksForInnovationCompany()) {
            candidates.add(computeInnovationReduction(profile, rules));
        }

        if (profile.isStudent() && profile.worksForInnovationCompany()) {
            candidates.add(computeCombinedStrategy(profile, rules));
        }

        TaxStrategy optimized = candidates.stream()
                .min(Comparator.comparing(TaxStrategy::totalTax))
                .orElse(currentStrategy);

        List<TaxStrategy> alternatives = candidates.stream()
                .filter(s -> !s.name().equals(optimized.name()))
                .sorted(Comparator.comparing(TaxStrategy::totalTax))
                .toList();

        return new TaxScenario(profile, currentStrategy, optimized, alternatives);
    }

    TaxStrategy computeBaseTax(FinancialProfile profile, List<FiscalRule> rules) {
        List<TaxBreakdown> breakdowns = new ArrayList<>();
        BigDecimal totalTax = BigDecimal.ZERO;

        FiscalRule incomeTaxRule = findRule(rules, RuleType.INCOME_TAX);
        BigDecimal incomeTax = profile.annualIncome().multiply(incomeTaxRule.rate());
        breakdowns.add(new TaxBreakdown("Income Tax", incomeTax, incomeTaxRule.ruleCode()));
        totalTax = totalTax.add(incomeTax);

        FiscalRule wealthRule = findRuleOrNull(rules, RuleType.WEALTH_TAX);
        if (wealthRule != null && profile.totalAssets().compareTo(wealthRule.threshold()) > 0) {
            BigDecimal taxableWealth = profile.totalAssets().subtract(wealthRule.threshold());
            BigDecimal wealthTax = taxableWealth.multiply(wealthRule.rate());
            breakdowns.add(new TaxBreakdown("Wealth Tax", wealthTax, wealthRule.ruleCode()));
            totalTax = totalTax.add(wealthTax);
        }

        FiscalRule dependentRule = findRuleOrNull(rules, RuleType.DEPENDENT_DEDUCTION);
        if (dependentRule != null && profile.dependents() > 0) {
            BigDecimal deduction = dependentRule.rate()
                    .multiply(BigDecimal.valueOf(profile.dependents()));
            if (dependentRule.maxBenefit() != null) {
                deduction = deduction.min(dependentRule.maxBenefit());
            }
            breakdowns.add(new TaxBreakdown("Dependent Deduction", deduction.negate(), dependentRule.ruleCode()));
            totalTax = totalTax.subtract(deduction);
        }

        totalTax = totalTax.max(BigDecimal.ZERO);
        BigDecimal effectiveRate = computeEffectiveRate(totalTax, profile.annualIncome());

        return new TaxStrategy("Standard", "Base tax calculation with no optimizations",
                totalTax, effectiveRate, breakdowns);
    }

    TaxStrategy computeStudentExemption(FinancialProfile profile, List<FiscalRule> rules) {
        FiscalRule studentRule = findRuleOrNull(rules, RuleType.STUDENT_EXEMPTION);
        if (studentRule == null) {
            return computeBaseTax(profile, rules);
        }

        List<TaxBreakdown> breakdowns = new ArrayList<>();
        BigDecimal totalTax = BigDecimal.ZERO;

        FiscalRule incomeTaxRule = findRule(rules, RuleType.INCOME_TAX);

        BigDecimal exemptAmount = studentRule.threshold() != null ? studentRule.threshold() : BigDecimal.ZERO;
        BigDecimal taxableIncome = profile.annualIncome().subtract(exemptAmount).max(BigDecimal.ZERO);
        BigDecimal incomeTax = taxableIncome.multiply(incomeTaxRule.rate());
        breakdowns.add(new TaxBreakdown("Income Tax (Student Exempt)", incomeTax, studentRule.ruleCode()));
        totalTax = totalTax.add(incomeTax);

        BigDecimal effectiveRate = computeEffectiveRate(totalTax, profile.annualIncome());

        return new TaxStrategy("Student Exemption",
                "Tax exemption for students on first " + exemptAmount + " of income",
                totalTax, effectiveRate, breakdowns);
    }

    TaxStrategy computeWealthTaxStrategy(FinancialProfile profile, List<FiscalRule> rules) {
        FiscalRule wealthRule = findRuleOrNull(rules, RuleType.WEALTH_TAX);
        if (wealthRule == null) {
            return computeBaseTax(profile, rules);
        }

        List<TaxBreakdown> breakdowns = new ArrayList<>();
        BigDecimal totalTax = BigDecimal.ZERO;

        FiscalRule incomeTaxRule = findRule(rules, RuleType.INCOME_TAX);
        BigDecimal incomeTax = profile.annualIncome().multiply(incomeTaxRule.rate());
        breakdowns.add(new TaxBreakdown("Income Tax", incomeTax, incomeTaxRule.ruleCode()));
        totalTax = totalTax.add(incomeTax);

        if (profile.totalAssets().compareTo(wealthRule.threshold()) > 0) {
            BigDecimal taxableWealth = profile.totalAssets().subtract(wealthRule.threshold());
            BigDecimal wealthTax = taxableWealth.multiply(wealthRule.rate());
            if (wealthRule.maxBenefit() != null) {
                wealthTax = wealthTax.min(wealthRule.maxBenefit());
            }
            breakdowns.add(new TaxBreakdown("Wealth Tax (Capped)", wealthTax, wealthRule.ruleCode()));
            totalTax = totalTax.add(wealthTax);
        }

        BigDecimal effectiveRate = computeEffectiveRate(totalTax, profile.annualIncome());

        return new TaxStrategy("Wealth Tax Optimized",
                "Wealth tax simulation with cap applied",
                totalTax, effectiveRate, breakdowns);
    }

    TaxStrategy computeInnovationReduction(FinancialProfile profile, List<FiscalRule> rules) {
        FiscalRule innovationRule = findRuleOrNull(rules, RuleType.INNOVATION_REDUCTION);
        if (innovationRule == null) {
            return computeBaseTax(profile, rules);
        }

        List<TaxBreakdown> breakdowns = new ArrayList<>();

        FiscalRule incomeTaxRule = findRule(rules, RuleType.INCOME_TAX);
        BigDecimal incomeTax = profile.annualIncome().multiply(incomeTaxRule.rate());

        BigDecimal reduction = incomeTax.multiply(innovationRule.rate());
        if (innovationRule.maxBenefit() != null) {
            reduction = reduction.min(innovationRule.maxBenefit());
        }

        BigDecimal reducedTax = incomeTax.subtract(reduction).max(BigDecimal.ZERO);
        breakdowns.add(new TaxBreakdown("Income Tax", incomeTax, incomeTaxRule.ruleCode()));
        breakdowns.add(new TaxBreakdown("Innovation Reduction", reduction.negate(), innovationRule.ruleCode()));

        BigDecimal effectiveRate = computeEffectiveRate(reducedTax, profile.annualIncome());

        return new TaxStrategy("Innovation Company Reduction",
                "Tax reduction for employees of innovation-certified companies",
                reducedTax, effectiveRate, breakdowns);
    }

    TaxStrategy computeCombinedStrategy(FinancialProfile profile, List<FiscalRule> rules) {
        FiscalRule studentRule = findRuleOrNull(rules, RuleType.STUDENT_EXEMPTION);
        FiscalRule innovationRule = findRuleOrNull(rules, RuleType.INNOVATION_REDUCTION);
        FiscalRule incomeTaxRule = findRule(rules, RuleType.INCOME_TAX);

        if (studentRule == null || innovationRule == null) {
            return computeBaseTax(profile, rules);
        }

        List<TaxBreakdown> breakdowns = new ArrayList<>();

        BigDecimal exemptAmount = studentRule.threshold() != null ? studentRule.threshold() : BigDecimal.ZERO;
        BigDecimal taxableIncome = profile.annualIncome().subtract(exemptAmount).max(BigDecimal.ZERO);
        BigDecimal incomeTax = taxableIncome.multiply(incomeTaxRule.rate());

        BigDecimal reduction = incomeTax.multiply(innovationRule.rate());
        if (innovationRule.maxBenefit() != null) {
            reduction = reduction.min(innovationRule.maxBenefit());
        }

        BigDecimal finalTax = incomeTax.subtract(reduction).max(BigDecimal.ZERO);

        breakdowns.add(new TaxBreakdown("Income Tax (Student Exempt)", incomeTax, studentRule.ruleCode()));
        breakdowns.add(new TaxBreakdown("Innovation Reduction", reduction.negate(), innovationRule.ruleCode()));

        BigDecimal effectiveRate = computeEffectiveRate(finalTax, profile.annualIncome());

        return new TaxStrategy("Combined Student + Innovation",
                "Student exemption combined with innovation company reduction",
                finalTax, effectiveRate, breakdowns);
    }

    private FiscalRule findRule(List<FiscalRule> rules, RuleType type) {
        return rules.stream()
                .filter(r -> r.type() == type)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing required fiscal rule: " + type));
    }

    private FiscalRule findRuleOrNull(List<FiscalRule> rules, RuleType type) {
        return rules.stream()
                .filter(r -> r.type() == type)
                .findFirst()
                .orElse(null);
    }

    private BigDecimal computeEffectiveRate(BigDecimal tax, BigDecimal income) {
        if (income.signum() == 0) {
            return BigDecimal.ZERO;
        }
        return tax.divide(income, 4, RoundingMode.HALF_UP);
    }
}
