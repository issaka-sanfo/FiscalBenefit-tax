package com.fiscalbenefit.tax.domain.port.out;

import com.fiscalbenefit.tax.domain.model.TaxScenario;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SimulationRepository {

    TaxScenario save(TaxScenario scenario);

    Optional<TaxScenario> findById(UUID id);

    List<TaxScenario> findByTaxpayerId(String taxpayerId);
}
