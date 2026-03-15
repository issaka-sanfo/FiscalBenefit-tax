package com.fiscalbenefit.tax.domain.port.out;

import com.fiscalbenefit.tax.domain.model.FiscalRule;

import java.util.List;

public interface FiscalRuleProvider {

    List<FiscalRule> fetchRules(String countryCode);
}
