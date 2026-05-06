package com.rbi.lending.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LoanComputationServiceTest {

    private final LoanComputationService computationService = new LoanComputationService();

    @Test
    void shouldCalculateEmiUsingExpectedFormula() {
        BigDecimal emi = computationService.calculateEmi(
                new BigDecimal("500000"),
                new BigDecimal("12.0"),
                36
        );

        assertEquals(new BigDecimal("16607.15"), emi);
    }

    @Test
    void shouldCalculateTotalPayableFromEmi() {
        BigDecimal total = computationService.calculateTotalPayable(new BigDecimal("16607.15"), 36);
        assertEquals(new BigDecimal("597857.40"), total);
    }
}
