package com.fiscalbenefit.tax.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "simulations")
public class SimulationEntity {

    @Id
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(name = "taxpayer_id", nullable = false)
    private String taxpayerId;

    @Column(name = "annual_income", nullable = false, precision = 15, scale = 2)
    private BigDecimal annualIncome;

    @Column(name = "total_assets", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalAssets;

    @Column(name = "is_student", nullable = false)
    private boolean isStudent;

    @Column(name = "works_for_innovation_company", nullable = false)
    private boolean worksForInnovationCompany;

    @Column(name = "tax_residence_country", nullable = false, length = 3)
    private String taxResidenceCountry;

    @Column(nullable = false)
    private int dependents;

    @Column(name = "current_tax", nullable = false, precision = 15, scale = 2)
    private BigDecimal currentTax;

    @Column(name = "optimized_tax", nullable = false, precision = 15, scale = 2)
    private BigDecimal optimizedTax;

    @Column(name = "current_strategy_name", nullable = false)
    private String currentStrategyName;

    @Column(name = "optimized_strategy_name", nullable = false)
    private String optimizedStrategyName;

    @Column(name = "total_savings", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalSavings;

    @Column(name = "scenario_data", columnDefinition = "TEXT")
    private String scenarioData;

    @Column(name = "simulated_at", nullable = false)
    private Instant simulatedAt;

    protected SimulationEntity() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getTaxpayerId() { return taxpayerId; }
    public void setTaxpayerId(String taxpayerId) { this.taxpayerId = taxpayerId; }

    public BigDecimal getAnnualIncome() { return annualIncome; }
    public void setAnnualIncome(BigDecimal annualIncome) { this.annualIncome = annualIncome; }

    public BigDecimal getTotalAssets() { return totalAssets; }
    public void setTotalAssets(BigDecimal totalAssets) { this.totalAssets = totalAssets; }

    public boolean isStudent() { return isStudent; }
    public void setStudent(boolean student) { isStudent = student; }

    public boolean isWorksForInnovationCompany() { return worksForInnovationCompany; }
    public void setWorksForInnovationCompany(boolean worksForInnovationCompany) {
        this.worksForInnovationCompany = worksForInnovationCompany;
    }

    public String getTaxResidenceCountry() { return taxResidenceCountry; }
    public void setTaxResidenceCountry(String taxResidenceCountry) { this.taxResidenceCountry = taxResidenceCountry; }

    public int getDependents() { return dependents; }
    public void setDependents(int dependents) { this.dependents = dependents; }

    public BigDecimal getCurrentTax() { return currentTax; }
    public void setCurrentTax(BigDecimal currentTax) { this.currentTax = currentTax; }

    public BigDecimal getOptimizedTax() { return optimizedTax; }
    public void setOptimizedTax(BigDecimal optimizedTax) { this.optimizedTax = optimizedTax; }

    public String getCurrentStrategyName() { return currentStrategyName; }
    public void setCurrentStrategyName(String currentStrategyName) { this.currentStrategyName = currentStrategyName; }

    public String getOptimizedStrategyName() { return optimizedStrategyName; }
    public void setOptimizedStrategyName(String optimizedStrategyName) { this.optimizedStrategyName = optimizedStrategyName; }

    public BigDecimal getTotalSavings() { return totalSavings; }
    public void setTotalSavings(BigDecimal totalSavings) { this.totalSavings = totalSavings; }

    public String getScenarioData() { return scenarioData; }
    public void setScenarioData(String scenarioData) { this.scenarioData = scenarioData; }

    public Instant getSimulatedAt() { return simulatedAt; }
    public void setSimulatedAt(Instant simulatedAt) { this.simulatedAt = simulatedAt; }
}
