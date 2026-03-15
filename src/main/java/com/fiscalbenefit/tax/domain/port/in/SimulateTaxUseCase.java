package com.fiscalbenefit.tax.domain.port.in;

import com.fiscalbenefit.tax.domain.model.FinancialProfile;
import com.fiscalbenefit.tax.domain.model.OptimizationResult;

import java.util.List;
import java.util.UUID;

public interface SimulateTaxUseCase {

    OptimizationResult simulate(FinancialProfile profile);

    OptimizationResult getSimulation(UUID scenarioId);

    List<OptimizationResult> getSimulationsByTaxpayer(String taxpayerId);
}
