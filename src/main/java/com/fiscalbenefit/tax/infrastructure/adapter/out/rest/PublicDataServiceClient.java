package com.fiscalbenefit.tax.infrastructure.adapter.out.rest;

import com.fiscalbenefit.tax.domain.model.FiscalRule;
import com.fiscalbenefit.tax.domain.port.out.FiscalRuleProvider;
import com.fiscalbenefit.tax.infrastructure.adapter.out.rest.dto.FiscalRuleDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class PublicDataServiceClient implements FiscalRuleProvider {

    private static final Logger log = LoggerFactory.getLogger(PublicDataServiceClient.class);

    private final RestClient restClient;

    public PublicDataServiceClient(
            RestClient.Builder restClientBuilder,
            @Value("${publicdata.service.base-url}") String baseUrl) {
        this.restClient = restClientBuilder.baseUrl(baseUrl).build();
    }

    @Override
    public List<FiscalRule> fetchRules(String countryCode) {
        log.info("Fetching fiscal rules for country: {}", countryCode);
        List<FiscalRuleDto> dtos = restClient.get()
                .uri("/api/v1/fiscal-rules?country={country}", countryCode)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        if (dtos == null || dtos.isEmpty()) {
            throw new IllegalStateException(
                    "No fiscal rules found for country: " + countryCode);
        }

        return dtos.stream().map(this::toDomain).toList();
    }

    private FiscalRule toDomain(FiscalRuleDto dto) {
        return new FiscalRule(
                dto.ruleCode(),
                dto.description(),
                FiscalRule.RuleType.valueOf(dto.type()),
                dto.rate(),
                dto.threshold(),
                dto.maxBenefit()
        );
    }
}
