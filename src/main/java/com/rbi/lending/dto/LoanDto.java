package com.rbi.lending.dto;

import com.rbi.lending.domain.LoanPurpose;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record LoanDto(
        @NotNull(message = "loan.amount is required")
        @Min(value = 10_000, message = "loan.amount must be between 10000 and 5000000")
        @Max(value = 5_000_000, message = "loan.amount must be between 10000 and 5000000")
        BigDecimal amount,
        @NotNull(message = "loan.tenureMonths is required")
        @Min(value = 6, message = "loan.tenureMonths must be between 6 and 360")
        @Max(value = 360, message = "loan.tenureMonths must be between 6 and 360")
        Integer tenureMonths,
        @NotNull(message = "loan.purpose is required")
        LoanPurpose purpose
) {
}
