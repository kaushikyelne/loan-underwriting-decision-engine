package com.rbi.lending.domain;

import java.math.BigDecimal;

public record InterestRateBreakdown(
        BigDecimal baseRate,
        BigDecimal riskPremium,
        BigDecimal employmentPremium,
        BigDecimal loanSizePremium,
        BigDecimal finalRate
) {
}
