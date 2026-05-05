package com.rbi.lending.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record CreateApplicationRequest(
        @NotNull(message = "applicant is required")
        @Valid
        ApplicantDto applicant,
        @NotNull(message = "loan is required")
        @Valid
        LoanDto loan
) {
}
