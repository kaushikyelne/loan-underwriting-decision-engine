package com.rbi.lending.dto;

import com.rbi.lending.domain.EmploymentType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ApplicantDto(
        @NotBlank(message = "applicant.name must not be blank")
        String name,
        @NotNull(message = "applicant.age is required")
        @Min(value = 21, message = "applicant.age must be between 21 and 60")
        @Max(value = 60, message = "applicant.age must be between 21 and 60")
        Integer age,
        @NotNull(message = "applicant.monthlyIncome is required")
        @Min(value = 1, message = "applicant.monthlyIncome must be greater than 0")
        BigDecimal monthlyIncome,
        @NotNull(message = "applicant.employmentType is required")
        EmploymentType employmentType,
        @NotNull(message = "applicant.creditScore is required")
        @Min(value = 300, message = "applicant.creditScore must be between 300 and 900")
        @Max(value = 900, message = "applicant.creditScore must be between 300 and 900")
        Integer creditScore
) {
}
