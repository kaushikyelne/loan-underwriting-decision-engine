package com.rbi.lending.domain;

import com.rbi.lending.dto.CreateApplicationRequest;

import java.math.BigDecimal;

public record LoanContext(
        String applicantName,
        Integer age,
        BigDecimal monthlyIncome,
        EmploymentType employmentType,
        Integer creditScore,
        BigDecimal loanAmount,
        Integer tenureMonths,
        LoanPurpose loanPurpose
) {
    public static LoanContext from(CreateApplicationRequest request) {
        return new LoanContext(
                request.applicant().name(),
                request.applicant().age(),
                request.applicant().monthlyIncome(),
                request.applicant().employmentType(),
                request.applicant().creditScore(),
                request.loan().amount(),
                request.loan().tenureMonths(),
                request.loan().purpose()
        );
    }
}
