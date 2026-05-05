package com.rbi.lending.service;

import com.rbi.lending.domain.LoanContext;
import com.rbi.lending.domain.RejectionReason;
import com.rbi.lending.domain.RuleEvaluationResult;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class OfferValidationService {

    public RuleEvaluationResult validate(LoanContext context, BigDecimal emi) {
        BigDecimal threshold = context.monthlyIncome()
                .multiply(new BigDecimal("50"))
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

        boolean passed = emi.compareTo(threshold) <= 0;
        return new RuleEvaluationResult(
                "OFFER_50_PERCENT_RULE",
                passed,
                passed ? null : RejectionReason.EMI_EXCEEDS_50_PERCENT_FOR_OFFER
        );
    }
}
