package com.fiscalbenefit.tax.infrastructure.adapter.out.persistence;

import com.fiscalbenefit.tax.infrastructure.adapter.out.persistence.entity.SimulationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SimulationJpaRepository extends JpaRepository<SimulationEntity, UUID> {

    List<SimulationEntity> findByTaxpayerIdOrderBySimulatedAtDesc(String taxpayerId);
}
