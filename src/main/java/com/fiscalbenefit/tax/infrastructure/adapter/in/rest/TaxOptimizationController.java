package com.fiscalbenefit.tax.infrastructure.adapter.in.rest;

import com.fiscalbenefit.tax.domain.model.FinancialProfile;
import com.fiscalbenefit.tax.domain.model.OptimizationResult;
import com.fiscalbenefit.tax.domain.port.in.SimulateTaxUseCase;
import com.fiscalbenefit.tax.infrastructure.adapter.in.rest.dto.FinancialProfileRequest;
import com.fiscalbenefit.tax.infrastructure.adapter.in.rest.dto.OptimizationResultResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tax/simulations")
public class TaxOptimizationController {

    private final SimulateTaxUseCase simulateTaxUseCase;

    public TaxOptimizationController(SimulateTaxUseCase simulateTaxUseCase) {
        this.simulateTaxUseCase = simulateTaxUseCase;
    }

    @PostMapping
    public ResponseEntity<OptimizationResultResponse> simulate(
            @Valid @RequestBody FinancialProfileRequest request) {
        FinancialProfile profile = mapToDomain(request);
        OptimizationResult result = simulateTaxUseCase.simulate(profile);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(OptimizationResultResponse.from(result));
    }

    @GetMapping("/{scenarioId}")
    public ResponseEntity<OptimizationResultResponse> getSimulation(@PathVariable UUID scenarioId) {
        OptimizationResult result = simulateTaxUseCase.getSimulation(scenarioId);
        return ResponseEntity.ok(OptimizationResultResponse.from(result));
    }

    @GetMapping
    public ResponseEntity<List<OptimizationResultResponse>> getByTaxpayer(
            @RequestParam String taxpayerId) {
        List<OptimizationResultResponse> results = simulateTaxUseCase
                .getSimulationsByTaxpayer(taxpayerId).stream()
                .map(OptimizationResultResponse::from)
                .toList();
        return ResponseEntity.ok(results);
    }

    private FinancialProfile mapToDomain(FinancialProfileRequest req) {
        return new FinancialProfile(
                req.taxpayerId(),
                req.annualIncome(),
                req.totalAssets(),
                req.isStudent(),
                req.worksForInnovationCompany(),
                req.taxResidenceCountry(),
                req.dependents()
        );
    }
}
