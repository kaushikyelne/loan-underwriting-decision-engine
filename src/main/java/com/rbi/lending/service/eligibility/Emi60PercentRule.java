package com.rbi.lending.service.eligibility;

import com.rbi.lending.domain.LoanContext;
import com.rbi.lending.domain.RejectionReason;
import com.rbi.lending.domain.RuleEvaluationResult;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
@Order(3)
public class Emi60PercentRule implements EligibilityRule {

    @Override
    public RuleEvaluationResult evaluate(LoanContext context, BigDecimal baseEmi) {
        BigDecimal threshold = context.monthlyIncome()
                .multiply(new BigDecimal("60"))
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

        boolean passed = baseEmi.compareTo(threshold) <= 0;
        return new RuleEvaluationResult(
                "EMI_60_PERCENT_RULE",
                passed,
                passed ? null : RejectionReason.EMI_EXCEEDS_60_PERCENT
        );
    }
}
