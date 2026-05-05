package com.rbi.lending.service.eligibility;

import com.rbi.lending.domain.LoanContext;
import com.rbi.lending.domain.RejectionReason;
import com.rbi.lending.domain.RuleEvaluationResult;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@Order(1)
public class CreditScoreRule implements EligibilityRule {

    @Override
    public RuleEvaluationResult evaluate(LoanContext context, BigDecimal baseEmi) {
        boolean passed = context.creditScore() >= 600;
        return new RuleEvaluationResult(
                "CREDIT_SCORE_RULE",
                passed,
                passed ? null : RejectionReason.CREDIT_SCORE_BELOW_THRESHOLD
        );
    }
}
