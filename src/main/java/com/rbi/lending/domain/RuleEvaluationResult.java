package com.rbi.lending.domain;

public record RuleEvaluationResult(
        String ruleName,
        boolean passed,
        RejectionReason rejectionReason
) {
}
