package com.rbi.lending.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record LoanApplicationRecord(
        UUID applicationId,
        ApplicationStatus status,
        RiskBand riskBand,
        LoanContext context,
        BigDecimal interestRate,
        Integer tenureMonths,
        BigDecimal emi,
        BigDecimal totalPayable,
        InterestRateBreakdown rateBreakdown,
        List<RuleEvaluationResult> ruleEvaluations,
        List<RejectionReason> rejectionReasons,
        Instant createdAt
) {
}
