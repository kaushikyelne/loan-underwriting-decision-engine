package com.rbi.lending.service.eligibility;

import com.rbi.lending.domain.RejectionReason;
import com.rbi.lending.domain.RuleEvaluationResult;

import java.util.List;

public record EligibilityEvaluationResult(
        List<RuleEvaluationResult> ruleEvaluations,
        List<RejectionReason> rejectionReasons
) {
}
