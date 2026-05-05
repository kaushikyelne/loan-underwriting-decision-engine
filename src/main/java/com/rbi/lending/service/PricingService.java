package com.rbi.lending.service;

import com.rbi.lending.domain.EmploymentType;
import com.rbi.lending.domain.InterestRateBreakdown;
import com.rbi.lending.domain.LoanContext;
import com.rbi.lending.domain.RiskBand;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class PricingService {

    public static final BigDecimal BASE_RATE = new BigDecimal("12.00");
    private static final BigDecimal MEDIUM_RISK_PREMIUM = new BigDecimal("1.50");
    private static final BigDecimal HIGH_RISK_PREMIUM = new BigDecimal("3.00");
    private static final BigDecimal SELF_EMPLOYED_PREMIUM = new BigDecimal("1.00");
    private static final BigDecimal LARGE_LOAN_PREMIUM = new BigDecimal("0.50");
    private static final BigDecimal LARGE_LOAN_THRESHOLD = new BigDecimal("1000000");

    public InterestRateBreakdown calculateBreakdown(LoanContext context, RiskBand riskBand) {
        BigDecimal riskPremium = switch (riskBand) {
            case LOW -> BigDecimal.ZERO;
            case MEDIUM -> MEDIUM_RISK_PREMIUM;
            case HIGH -> HIGH_RISK_PREMIUM;
        };

        BigDecimal employmentPremium = EmploymentType.SELF_EMPLOYED.equals(context.employmentType())
                ? SELF_EMPLOYED_PREMIUM
                : BigDecimal.ZERO;

        BigDecimal loanSizePremium = context.loanAmount().compareTo(LARGE_LOAN_THRESHOLD) > 0
                ? LARGE_LOAN_PREMIUM
                : BigDecimal.ZERO;

        BigDecimal finalRate = BASE_RATE
                .add(riskPremium)
                .add(employmentPremium)
                .add(loanSizePremium)
                .setScale(2, RoundingMode.HALF_UP);

        return new InterestRateBreakdown(
                BASE_RATE,
                riskPremium,
                employmentPremium,
                loanSizePremium,
                finalRate
        );
    }

    public InterestRateBreakdown baseRateOnlyBreakdown() {
        return new InterestRateBreakdown(
                BASE_RATE,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BASE_RATE
        );
    }
}
