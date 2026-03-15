package com.fiscalbenefit.tax.infrastructure.config;

import com.fiscalbenefit.tax.domain.service.TaxOptimizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DomainConfig {

    @Bean
    public TaxOptimizer taxOptimizer() {
        return new TaxOptimizer();
    }
}
