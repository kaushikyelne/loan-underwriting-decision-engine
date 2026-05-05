package com.rbi.lending.service.eligibility;

import com.rbi.lending.domain.LoanContext;
import com.rbi.lending.domain.RuleEvaluationResult;

import java.math.BigDecimal;

public interface EligibilityRule {
    RuleEvaluationResult evaluate(LoanContext context, BigDecimal baseEmi);
}
