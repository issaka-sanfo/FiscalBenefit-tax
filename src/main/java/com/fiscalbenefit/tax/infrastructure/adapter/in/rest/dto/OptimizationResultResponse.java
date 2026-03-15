package com.fiscalbenefit.tax.infrastructure.adapter.in.rest.dto;

import com.fiscalbenefit.tax.domain.model.OptimizationResult;
import com.fiscalbenefit.tax.domain.model.TaxBreakdown;
import com.fiscalbenefit.tax.domain.model.TaxStrategy;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record OptimizationResultResponse(
        UUID scenarioId,
        String taxpayerId,
        StrategyResponse currentStrategy,
        StrategyResponse optimizedStrategy,
        List<StrategyResponse> alternativeStrategies,
        BigDecimal totalSavings,
        BigDecimal savingsPercentage
) {
    public record StrategyResponse(
            String name,
            String description,
            BigDecimal totalTax,
            BigDecimal effectiveRate,
            List<BreakdownResponse> breakdowns
    ) {
        public static StrategyResponse from(TaxStrategy strategy) {
            return new StrategyResponse(
                    strategy.name(),
                    strategy.description(),
                    strategy.totalTax(),
                    strategy.effectiveRate(),
                    strategy.breakdowns().stream().map(BreakdownResponse::from).toList()
            );
        }
    }

    public record BreakdownResponse(String label, BigDecimal amount, String appliedRuleCode) {
        public static BreakdownResponse from(TaxBreakdown breakdown) {
            return new BreakdownResponse(breakdown.label(), breakdown.amount(), breakdown.appliedRuleCode());
        }
    }

    public static OptimizationResultResponse from(OptimizationResult result) {
        return new OptimizationResultResponse(
                result.scenarioId(),
                result.taxpayerId(),
                StrategyResponse.from(result.currentStrategy()),
                StrategyResponse.from(result.optimizedStrategy()),
                result.alternativeStrategies().stream().map(StrategyResponse::from).toList(),
                result.totalSavings(),
                result.savingsPercentage()
        );
    }
}
