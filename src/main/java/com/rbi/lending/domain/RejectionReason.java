package com.rbi.lending.domain;

public enum RejectionReason {
    CREDIT_SCORE_BELOW_THRESHOLD,
    AGE_TENURE_LIMIT_EXCEEDED,
    EMI_EXCEEDS_60_PERCENT,
    EMI_EXCEEDS_50_PERCENT_FOR_OFFER
}
