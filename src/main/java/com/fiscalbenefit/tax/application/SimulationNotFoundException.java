package com.fiscalbenefit.tax.application;

import java.util.UUID;

public class SimulationNotFoundException extends RuntimeException {

    public SimulationNotFoundException(UUID scenarioId) {
        super("Simulation not found: " + scenarioId);
    }
}
