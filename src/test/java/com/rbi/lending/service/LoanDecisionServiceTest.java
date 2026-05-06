package com.rbi.lending.service;

import com.rbi.lending.domain.ApplicationStatus;
import com.rbi.lending.domain.EmploymentType;
import com.rbi.lending.domain.LoanPurpose;
import com.rbi.lending.domain.RiskBand;
import com.rbi.lending.dto.ApplicantDto;
import com.rbi.lending.dto.ApplicationResponse;
import com.rbi.lending.dto.CreateApplicationRequest;
import com.rbi.lending.dto.LoanDto;
import com.rbi.lending.repository.InMemoryLoanApplicationRepository;
import com.rbi.lending.service.eligibility.AgeTenureRule;
import com.rbi.lending.service.eligibility.CreditScoreRule;
import com.rbi.lending.service.eligibility.EligibilityEngine;
import com.rbi.lending.service.eligibility.Emi60PercentRule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoanDecisionServiceTest {

    private LoanDecisionService decisionService;
    private RiskClassificationService riskClassificationService;

    @BeforeEach
    void setUp() {
        LoanComputationService computationService = new LoanComputationService();
        EligibilityEngine eligibilityEngine = new EligibilityEngine(
                List.of(new CreditScoreRule(), new AgeTenureRule(), new Emi60PercentRule())
        );
        riskClassificationService = new RiskClassificationService();
        decisionService = new LoanDecisionService(
                computationService,
                eligibilityEngine,
                riskClassificationService,
                new PricingService(),
                new OfferValidationService(),
                new InMemoryLoanApplicationRepository()
        );
    }

    @Test
    void shouldClassifyRiskBandCorrectly() {
        assertEquals(RiskBand.LOW, riskClassificationService.classify(750));
        assertEquals(RiskBand.MEDIUM, riskClassificationService.classify(700));
        assertEquals(RiskBand.HIGH, riskClassificationService.classify(610));
    }

    @Test
    void shouldRejectWhenCreditScoreIsBelowThreshold() {
        CreateApplicationRequest request = buildRequest(550, 30, new BigDecimal("75000"), 500_000, 36);

        ApplicationResponse response = decisionService.createApplication(request);

        assertEquals(ApplicationStatus.REJECTED, response.status());
        assertTrue(response.rejectionReasons().contains("CREDIT_SCORE_BELOW_THRESHOLD"));
    }

    @Test
    void shouldRejectWhenAgeTenureLimitExceeds65() {
        CreateApplicationRequest request = buildRequest(720, 60, new BigDecimal("90000"), 300_000, 84);

        ApplicationResponse response = decisionService.createApplication(request);

        assertEquals(ApplicationStatus.REJECTED, response.status());
        assertTrue(response.rejectionReasons().contains("AGE_TENURE_LIMIT_EXCEEDED"));
    }

    @Test
    void shouldApproveWhenAllEligibilityAndOfferRulesPass() {
        CreateApplicationRequest request = buildRequest(780, 32, new BigDecimal("120000"), 500_000, 36);

        ApplicationResponse response = decisionService.createApplication(request);

        assertEquals(ApplicationStatus.APPROVED, response.status());
        assertEquals(RiskBand.LOW, response.riskBand());
        assertTrue(response.offer().emi().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    void shouldReturnRejectionsInDeterministicRuleOrder() {
        CreateApplicationRequest request = buildRequest(550, 60, new BigDecimal("10000"), 500_000, 84);

        ApplicationResponse response = decisionService.createApplication(request);

        assertEquals(
                List.of(
                        "CREDIT_SCORE_BELOW_THRESHOLD",
                        "AGE_TENURE_LIMIT_EXCEEDED",
                        "EMI_EXCEEDS_60_PERCENT"
                ),
                response.rejectionReasons()
        );
    }

    @Test
    void shouldApproveWhenEmiIsExactly50PercentOfIncome() {
        CreateApplicationRequest request = buildRequest(780, 32, new BigDecimal("33214.30"), 500_000, 36);

        ApplicationResponse response = decisionService.createApplication(request);

        assertEquals(ApplicationStatus.APPROVED, response.status());
        assertEquals(new BigDecimal("16607.15"), response.offer().emi());
    }

    @Test
    void shouldNotRejectOn60PercentBoundaryButFailOfferRule() {
        CreateApplicationRequest request = buildRequest(780, 32, new BigDecimal("27678.58"), 500_000, 36);

        ApplicationResponse response = decisionService.createApplication(request);

        assertEquals(ApplicationStatus.REJECTED, response.status());
        assertEquals(List.of("EMI_EXCEEDS_50_PERCENT_FOR_OFFER"), response.rejectionReasons());
    }

    @Test
    void shouldProduceDeterministicDecisionForSameInput() {
        CreateApplicationRequest request = buildRequest(780, 32, new BigDecimal("120000"), 500_000, 36);

        ApplicationResponse first = decisionService.createApplication(request);
        ApplicationResponse second = decisionService.createApplication(request);

        assertEquals(first.status(), second.status());
        assertEquals(first.riskBand(), second.riskBand());
        assertEquals(first.offer().interestRate(), second.offer().interestRate());
        assertEquals(first.offer().emi(), second.offer().emi());
        assertEquals(first.offer().totalPayable(), second.offer().totalPayable());
    }

    private CreateApplicationRequest buildRequest(
            int creditScore,
            int age,
            BigDecimal monthlyIncome,
            int amount,
            int tenure
    ) {
        ApplicantDto applicant = new ApplicantDto(
                "Test User",
                age,
                monthlyIncome,
                EmploymentType.SALARIED,
                creditScore
        );
        LoanDto loan = new LoanDto(
                BigDecimal.valueOf(amount),
                tenure,
                LoanPurpose.PERSONAL
        );
        return new CreateApplicationRequest(applicant, loan);
    }
}
