package com.fiscalbenefit.tax.application;

import com.fiscalbenefit.tax.domain.model.*;
import com.fiscalbenefit.tax.domain.model.FiscalRule.RuleType;
import com.fiscalbenefit.tax.domain.port.out.FiscalRuleProvider;
import com.fiscalbenefit.tax.domain.port.out.SimulationRepository;
import com.fiscalbenefit.tax.domain.service.TaxOptimizer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SimulateTaxServiceTest {

    @Mock
    private FiscalRuleProvider fiscalRuleProvider;
    @Mock
    private SimulationRepository simulationRepository;

    private SimulateTaxService service;

    private final List<FiscalRule> testRules = List.of(
            new FiscalRule("IT-001", "Income Tax 30%", RuleType.INCOME_TAX,
                    new BigDecimal("0.30"), null, null),
            new FiscalRule("SE-001", "Student Exemption", RuleType.STUDENT_EXEMPTION,
                    BigDecimal.ZERO, new BigDecimal("15000"), null),
            new FiscalRule("IR-001", "Innovation Reduction 25%", RuleType.INNOVATION_REDUCTION,
                    new BigDecimal("0.25"), null, new BigDecimal("10000"))
    );

    @BeforeEach
    void setUp() {
        TaxOptimizer optimizer = new TaxOptimizer();
        service = new SimulateTaxService(optimizer, fiscalRuleProvider, simulationRepository);
    }

    @Test
    void simulate_fetchesRulesAndSavesResult() {
        FinancialProfile profile = new FinancialProfile(
                "TX-100", new BigDecimal("50000"), BigDecimal.ZERO,
                true, false, "FR", 0);

        when(fiscalRuleProvider.fetchRules("FR")).thenReturn(testRules);
        when(simulationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        OptimizationResult result = service.simulate(profile);

        assertNotNull(result);
        assertEquals("TX-100", result.taxpayerId());
        assertNotNull(result.scenarioId());
        assertTrue(result.totalSavings().signum() > 0);
        verify(fiscalRuleProvider).fetchRules("FR");
        verify(simulationRepository).save(any(TaxScenario.class));
    }

    @Test
    void simulate_returnsCorrectSavingsPercentage() {
        FinancialProfile profile = new FinancialProfile(
                "TX-101", new BigDecimal("60000"), BigDecimal.ZERO,
                true, false, "FR", 0);

        when(fiscalRuleProvider.fetchRules("FR")).thenReturn(testRules);
        when(simulationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        OptimizationResult result = service.simulate(profile);

        // Standard: 60000 * 0.30 = 18000
        // Student: (60000 - 15000) * 0.30 = 13500
        // Savings: 4500 / 18000 * 100 = 25.00%
        assertEquals(new BigDecimal("25.00"), result.savingsPercentage());
    }

    @Test
    void getSimulation_returnsResult() {
        UUID id = UUID.randomUUID();
        FinancialProfile profile = new FinancialProfile(
                "TX-102", new BigDecimal("50000"), BigDecimal.ZERO,
                false, false, "FR", 0);
        TaxStrategy strategy = new TaxStrategy("Standard", "Base", new BigDecimal("15000"),
                new BigDecimal("0.30"), List.of());
        TaxScenario scenario = new TaxScenario(id, profile, strategy, strategy, List.of(),
                java.time.Instant.now());

        when(simulationRepository.findById(id)).thenReturn(Optional.of(scenario));

        OptimizationResult result = service.getSimulation(id);
        assertEquals(id, result.scenarioId());
    }

    @Test
    void getSimulation_throwsWhenNotFound() {
        UUID id = UUID.randomUUID();
        when(simulationRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(SimulationNotFoundException.class, () -> service.getSimulation(id));
    }

    @Test
    void getSimulationsByTaxpayer_returnsList() {
        FinancialProfile profile = new FinancialProfile(
                "TX-103", new BigDecimal("50000"), BigDecimal.ZERO,
                false, false, "FR", 0);
        TaxStrategy strategy = new TaxStrategy("Standard", "Base", new BigDecimal("15000"),
                new BigDecimal("0.30"), List.of());
        TaxScenario scenario = new TaxScenario(profile, strategy, strategy, List.of());

        when(simulationRepository.findByTaxpayerId("TX-103")).thenReturn(List.of(scenario));

        List<OptimizationResult> results = service.getSimulationsByTaxpayer("TX-103");
        assertEquals(1, results.size());
        assertEquals("TX-103", results.getFirst().taxpayerId());
    }
}
