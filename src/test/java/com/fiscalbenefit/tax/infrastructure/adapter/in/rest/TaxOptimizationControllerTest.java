package com.fiscalbenefit.tax.infrastructure.adapter.in.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fiscalbenefit.tax.application.SimulationNotFoundException;
import com.fiscalbenefit.tax.domain.model.OptimizationResult;
import com.fiscalbenefit.tax.domain.model.TaxStrategy;
import com.fiscalbenefit.tax.domain.port.in.SimulateTaxUseCase;
import com.fiscalbenefit.tax.infrastructure.adapter.in.rest.dto.FinancialProfileRequest;
import com.fiscalbenefit.tax.infrastructure.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaxOptimizationController.class)
@Import(SecurityConfig.class)
class TaxOptimizationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private SimulateTaxUseCase simulateTaxUseCase;

    @Test
    void simulate_returns201WithResult() throws Exception {
        FinancialProfileRequest request = new FinancialProfileRequest(
                "TX-200", new BigDecimal("60000"), BigDecimal.ZERO,
                true, false, "FR", 0);

        UUID scenarioId = UUID.randomUUID();
        TaxStrategy current = new TaxStrategy("Standard", "Base",
                new BigDecimal("18000"), new BigDecimal("0.3000"), List.of());
        TaxStrategy optimized = new TaxStrategy("Student Exemption", "Student",
                new BigDecimal("13500"), new BigDecimal("0.2250"), List.of());
        OptimizationResult result = new OptimizationResult(
                scenarioId, "TX-200", current, optimized, List.of(),
                new BigDecimal("4500"), new BigDecimal("25.00"));

        when(simulateTaxUseCase.simulate(any())).thenReturn(result);

        mockMvc.perform(post("/api/v1/tax/simulations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.scenarioId").value(scenarioId.toString()))
                .andExpect(jsonPath("$.taxpayerId").value("TX-200"))
                .andExpect(jsonPath("$.totalSavings").value(4500))
                .andExpect(jsonPath("$.savingsPercentage").value(25.00))
                .andExpect(jsonPath("$.currentStrategy.name").value("Standard"))
                .andExpect(jsonPath("$.optimizedStrategy.name").value("Student Exemption"));
    }

    @Test
    void simulate_returns400ForInvalidInput() throws Exception {
        String invalidJson = """
                {
                    "taxpayerId": "",
                    "annualIncome": -1000,
                    "totalAssets": 0,
                    "taxResidenceCountry": ""
                }
                """;

        mockMvc.perform(post("/api/v1/tax/simulations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getSimulation_returns200() throws Exception {
        UUID scenarioId = UUID.randomUUID();
        TaxStrategy strategy = new TaxStrategy("Standard", "Base",
                new BigDecimal("18000"), new BigDecimal("0.3000"), List.of());
        OptimizationResult result = new OptimizationResult(
                scenarioId, "TX-201", strategy, strategy, List.of(),
                BigDecimal.ZERO, BigDecimal.ZERO);

        when(simulateTaxUseCase.getSimulation(scenarioId)).thenReturn(result);

        mockMvc.perform(get("/api/v1/tax/simulations/{id}", scenarioId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.scenarioId").value(scenarioId.toString()));
    }

    @Test
    void getSimulation_returns404WhenNotFound() throws Exception {
        UUID scenarioId = UUID.randomUUID();
        when(simulateTaxUseCase.getSimulation(scenarioId))
                .thenThrow(new SimulationNotFoundException(scenarioId));

        mockMvc.perform(get("/api/v1/tax/simulations/{id}", scenarioId))
                .andExpect(status().isNotFound());
    }

    @Test
    void getByTaxpayer_returnsList() throws Exception {
        TaxStrategy strategy = new TaxStrategy("Standard", "Base",
                new BigDecimal("18000"), new BigDecimal("0.3000"), List.of());
        OptimizationResult result = new OptimizationResult(
                UUID.randomUUID(), "TX-202", strategy, strategy, List.of(),
                BigDecimal.ZERO, BigDecimal.ZERO);

        when(simulateTaxUseCase.getSimulationsByTaxpayer("TX-202")).thenReturn(List.of(result));

        mockMvc.perform(get("/api/v1/tax/simulations")
                        .param("taxpayerId", "TX-202"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].taxpayerId").value("TX-202"));
    }
}
