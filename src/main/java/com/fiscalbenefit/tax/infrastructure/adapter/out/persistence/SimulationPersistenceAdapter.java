package com.fiscalbenefit.tax.infrastructure.adapter.out.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fiscalbenefit.tax.domain.model.*;
import com.fiscalbenefit.tax.domain.port.out.SimulationRepository;
import com.fiscalbenefit.tax.infrastructure.adapter.out.persistence.entity.SimulationEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class SimulationPersistenceAdapter implements SimulationRepository {

    private final SimulationJpaRepository jpaRepository;
    private final ObjectMapper objectMapper;

    public SimulationPersistenceAdapter(SimulationJpaRepository jpaRepository, ObjectMapper objectMapper) {
        this.jpaRepository = jpaRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public TaxScenario save(TaxScenario scenario) {
        SimulationEntity entity = toEntity(scenario);
        jpaRepository.save(entity);
        return scenario;
    }

    @Override
    public Optional<TaxScenario> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<TaxScenario> findByTaxpayerId(String taxpayerId) {
        return jpaRepository.findByTaxpayerIdOrderBySimulatedAtDesc(taxpayerId).stream()
                .map(this::toDomain)
                .toList();
    }

    private SimulationEntity toEntity(TaxScenario scenario) {
        SimulationEntity entity = new SimulationEntity();
        entity.setId(scenario.getId());
        entity.setTaxpayerId(scenario.getProfile().taxpayerId());
        entity.setAnnualIncome(scenario.getProfile().annualIncome());
        entity.setTotalAssets(scenario.getProfile().totalAssets());
        entity.setStudent(scenario.getProfile().isStudent());
        entity.setWorksForInnovationCompany(scenario.getProfile().worksForInnovationCompany());
        entity.setTaxResidenceCountry(scenario.getProfile().taxResidenceCountry());
        entity.setDependents(scenario.getProfile().dependents());
        entity.setCurrentTax(scenario.getCurrentStrategy().totalTax());
        entity.setOptimizedTax(scenario.getOptimizedStrategy().totalTax());
        entity.setCurrentStrategyName(scenario.getCurrentStrategy().name());
        entity.setOptimizedStrategyName(scenario.getOptimizedStrategy().name());
        entity.setTotalSavings(scenario.totalSavings());
        entity.setSimulatedAt(scenario.getSimulatedAt());
        try {
            ScenarioSnapshot snapshot = new ScenarioSnapshot(
                    scenario.getCurrentStrategy(),
                    scenario.getOptimizedStrategy(),
                    scenario.getAlternativeStrategies()
            );
            entity.setScenarioData(objectMapper.writeValueAsString(snapshot));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize scenario data", e);
        }
        return entity;
    }

    private TaxScenario toDomain(SimulationEntity entity) {
        try {
            ScenarioSnapshot snapshot = objectMapper.readValue(entity.getScenarioData(), ScenarioSnapshot.class);
            FinancialProfile profile = new FinancialProfile(
                    entity.getTaxpayerId(),
                    entity.getAnnualIncome(),
                    entity.getTotalAssets(),
                    entity.isStudent(),
                    entity.isWorksForInnovationCompany(),
                    entity.getTaxResidenceCountry(),
                    entity.getDependents()
            );
            return new TaxScenario(
                    entity.getId(),
                    profile,
                    snapshot.currentStrategy(),
                    snapshot.optimizedStrategy(),
                    snapshot.alternativeStrategies(),
                    entity.getSimulatedAt()
            );
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to deserialize scenario data", e);
        }
    }

    private record ScenarioSnapshot(
            TaxStrategy currentStrategy,
            TaxStrategy optimizedStrategy,
            List<TaxStrategy> alternativeStrategies
    ) {}
}
