package com.rbi.lending.service;

import com.rbi.lending.domain.EmploymentType;
import com.rbi.lending.domain.LoanContext;
import com.rbi.lending.domain.LoanPurpose;
import com.rbi.lending.domain.RiskBand;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PricingServiceTest {

    private final PricingService pricingService = new PricingService();

    @Test
    void shouldApplyAllPremiumsForHighRiskSelfEmployedLargeLoan() {
        LoanContext context = new LoanContext(
                "Applicant",
                32,
                new BigDecimal("100000"),
                EmploymentType.SELF_EMPLOYED,
                620,
                new BigDecimal("1500000"),
                60,
                LoanPurpose.HOME
        );

        BigDecimal finalRate = pricingService.calculateBreakdown(context, RiskBand.HIGH).finalRate();

        assertEquals(new BigDecimal("16.50"), finalRate);
    }

    @Test
    void shouldKeepOnlyBaseRateForLowRiskSalariedSmallLoan() {
        LoanContext context = new LoanContext(
                "Applicant",
                32,
                new BigDecimal("100000"),
                EmploymentType.SALARIED,
                780,
                new BigDecimal("500000"),
                36,
                LoanPurpose.PERSONAL
        );

        BigDecimal finalRate = pricingService.calculateBreakdown(context, RiskBand.LOW).finalRate();

        assertEquals(new BigDecimal("12.00"), finalRate);
    }
}
