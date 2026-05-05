package com.rbi.lending.service.eligibility;

import com.rbi.lending.domain.LoanContext;
import com.rbi.lending.domain.RejectionReason;
import com.rbi.lending.domain.RuleEvaluationResult;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class EligibilityEngine {

    private final List<EligibilityRule> rules;

    public EligibilityEngine(List<EligibilityRule> rules) {
        this.rules = List.copyOf(rules);
    }

    public EligibilityEvaluationResult evaluate(LoanContext context, BigDecimal baseEmi) {
        List<RuleEvaluationResult> evaluations = rules.stream()
                .map(rule -> rule.evaluate(context, baseEmi))
                .toList();

        List<RejectionReason> rejectionReasons = evaluations.stream()
                .filter(evaluation -> !evaluation.passed())
                .map(RuleEvaluationResult::rejectionReason)
                .toList();

        return new EligibilityEvaluationResult(evaluations, rejectionReasons);
    }
}
