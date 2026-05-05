package com.rbi.lending.service.eligibility;

import com.rbi.lending.domain.LoanContext;
import com.rbi.lending.domain.RejectionReason;
import com.rbi.lending.domain.RuleEvaluationResult;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
@Order(2)
public class AgeTenureRule implements EligibilityRule {

    @Override
    public RuleEvaluationResult evaluate(LoanContext context, BigDecimal baseEmi) {
        BigDecimal ageWithTenureYears = BigDecimal.valueOf(context.age())
                .add(BigDecimal.valueOf(context.tenureMonths()).divide(new BigDecimal("12"), 2, RoundingMode.HALF_UP));

        boolean passed = ageWithTenureYears.compareTo(new BigDecimal("65")) <= 0;
        return new RuleEvaluationResult(
                "AGE_TENURE_RULE",
                passed,
                passed ? null : RejectionReason.AGE_TENURE_LIMIT_EXCEEDED
        );
    }
}
