package com.fiscalbenefit.tax.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class FinancialProfileTest {

    @Test
    void validProfile_createsSuccessfully() {
        FinancialProfile profile = new FinancialProfile(
                "TX-001", new BigDecimal("50000"), new BigDecimal("100000"),
                true, false, "FR", 2);

        assertEquals("TX-001", profile.taxpayerId());
        assertTrue(profile.isStudent());
        assertEquals(2, profile.dependents());
    }

    @Test
    void nullTaxpayerId_throwsException() {
        assertThrows(NullPointerException.class, () ->
                new FinancialProfile(null, BigDecimal.ZERO, BigDecimal.ZERO,
                        false, false, "FR", 0));
    }

    @Test
    void negativeIncome_throwsException() {
        assertThrows(IllegalArgumentException.class, () ->
                new FinancialProfile("TX-001", new BigDecimal("-1"), BigDecimal.ZERO,
                        false, false, "FR", 0));
    }

    @Test
    void negativeAssets_throwsException() {
        assertThrows(IllegalArgumentException.class, () ->
                new FinancialProfile("TX-001", BigDecimal.ZERO, new BigDecimal("-1"),
                        false, false, "FR", 0));
    }

    @Test
    void negativeDependents_throwsException() {
        assertThrows(IllegalArgumentException.class, () ->
                new FinancialProfile("TX-001", BigDecimal.ZERO, BigDecimal.ZERO,
                        false, false, "FR", -1));
    }
}
