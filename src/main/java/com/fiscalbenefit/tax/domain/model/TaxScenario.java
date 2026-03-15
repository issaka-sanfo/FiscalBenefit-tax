package com.fiscalbenefit.tax.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class TaxScenario {

    private final UUID id;
    private final FinancialProfile profile;
    private final TaxStrategy currentStrategy;
    private final TaxStrategy optimizedStrategy;
    private final List<TaxStrategy> alternativeStrategies;
    private final Instant simulatedAt;

    public TaxScenario(FinancialProfile profile,
                       TaxStrategy currentStrategy,
                       TaxStrategy optimizedStrategy,
                       List<TaxStrategy> alternativeStrategies) {
        this.id = UUID.randomUUID();
        this.profile = profile;
        this.currentStrategy = currentStrategy;
        this.optimizedStrategy = optimizedStrategy;
        this.alternativeStrategies = List.copyOf(alternativeStrategies);
        this.simulatedAt = Instant.now();
    }

    public TaxScenario(UUID id, FinancialProfile profile,
                       TaxStrategy currentStrategy,
                       TaxStrategy optimizedStrategy,
                       List<TaxStrategy> alternativeStrategies,
                       Instant simulatedAt) {
        this.id = id;
        this.profile = profile;
        this.currentStrategy = currentStrategy;
        this.optimizedStrategy = optimizedStrategy;
        this.alternativeStrategies = List.copyOf(alternativeStrategies);
        this.simulatedAt = simulatedAt;
    }

    public BigDecimal totalSavings() {
        return optimizedStrategy.savingsComparedTo(currentStrategy);
    }

    public UUID getId() { return id; }
    public FinancialProfile getProfile() { return profile; }
    public TaxStrategy getCurrentStrategy() { return currentStrategy; }
    public TaxStrategy getOptimizedStrategy() { return optimizedStrategy; }
    public List<TaxStrategy> getAlternativeStrategies() { return alternativeStrategies; }
    public Instant getSimulatedAt() { return simulatedAt; }
}
