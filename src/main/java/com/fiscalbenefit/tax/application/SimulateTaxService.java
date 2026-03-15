package com.fiscalbenefit.tax.application;

import com.fiscalbenefit.tax.domain.model.*;
import com.fiscalbenefit.tax.domain.port.in.SimulateTaxUseCase;
import com.fiscalbenefit.tax.domain.port.out.FiscalRuleProvider;
import com.fiscalbenefit.tax.domain.port.out.SimulationRepository;
import com.fiscalbenefit.tax.domain.service.TaxOptimizer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class SimulateTaxService implements SimulateTaxUseCase {

    private final TaxOptimizer taxOptimizer;
    private final FiscalRuleProvider fiscalRuleProvider;
    private final SimulationRepository simulationRepository;

    public SimulateTaxService(TaxOptimizer taxOptimizer,
                              FiscalRuleProvider fiscalRuleProvider,
                              SimulationRepository simulationRepository) {
        this.taxOptimizer = taxOptimizer;
        this.fiscalRuleProvider = fiscalRuleProvider;
        this.simulationRepository = simulationRepository;
    }

    @Override
    public OptimizationResult simulate(FinancialProfile profile) {
        List<FiscalRule> rules = fiscalRuleProvider.fetchRules(profile.taxResidenceCountry());
        TaxScenario scenario = taxOptimizer.optimize(profile, rules);
        simulationRepository.save(scenario);
        return OptimizationResult.fromScenario(scenario);
    }

    @Override
    @Transactional(readOnly = true)
    public OptimizationResult getSimulation(UUID scenarioId) {
        TaxScenario scenario = simulationRepository.findById(scenarioId)
                .orElseThrow(() -> new SimulationNotFoundException(scenarioId));
        return OptimizationResult.fromScenario(scenario);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OptimizationResult> getSimulationsByTaxpayer(String taxpayerId) {
        return simulationRepository.findByTaxpayerId(taxpayerId).stream()
                .map(OptimizationResult::fromScenario)
                .toList();
    }
}
