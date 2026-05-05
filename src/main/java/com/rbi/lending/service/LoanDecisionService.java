package com.rbi.lending.service;

import com.rbi.lending.domain.ApplicationStatus;
import com.rbi.lending.domain.InterestRateBreakdown;
import com.rbi.lending.domain.LoanApplicationRecord;
import com.rbi.lending.domain.LoanContext;
import com.rbi.lending.domain.RejectionReason;
import com.rbi.lending.domain.RiskBand;
import com.rbi.lending.domain.RuleEvaluationResult;
import com.rbi.lending.dto.ApplicationResponse;
import com.rbi.lending.dto.CreateApplicationRequest;
import com.rbi.lending.dto.OfferDto;
import com.rbi.lending.repository.LoanApplicationRepository;
import com.rbi.lending.service.eligibility.EligibilityEngine;
import com.rbi.lending.service.eligibility.EligibilityEvaluationResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class LoanDecisionService {

    private static final Logger log = LoggerFactory.getLogger(LoanDecisionService.class);

    private final LoanComputationService computationService;
    private final EligibilityEngine eligibilityEngine;
    private final RiskClassificationService riskClassificationService;
    private final PricingService pricingService;
    private final OfferValidationService offerValidationService;
    private final LoanApplicationRepository repository;

    public LoanDecisionService(
            LoanComputationService computationService,
            EligibilityEngine eligibilityEngine,
            RiskClassificationService riskClassificationService,
            PricingService pricingService,
            OfferValidationService offerValidationService,
            LoanApplicationRepository repository
    ) {
        this.computationService = computationService;
        this.eligibilityEngine = eligibilityEngine;
        this.riskClassificationService = riskClassificationService;
        this.pricingService = pricingService;
        this.offerValidationService = offerValidationService;
        this.repository = repository;
    }

    public ApplicationResponse createApplication(CreateApplicationRequest request) {
        LoanContext context = LoanContext.from(request);
        UUID applicationId = UUID.randomUUID();
        Instant createdAt = Instant.now();

        BigDecimal baseEmi = computationService.calculateEmi(
                context.loanAmount(),
                PricingService.BASE_RATE,
                context.tenureMonths()
        );
        BigDecimal baseTotalPayable = computationService.calculateTotalPayable(baseEmi, context.tenureMonths());
        InterestRateBreakdown baseBreakdown = pricingService.baseRateOnlyBreakdown();

        EligibilityEvaluationResult eligibilityResult = eligibilityEngine.evaluate(context, baseEmi);
        if (!eligibilityResult.rejectionReasons().isEmpty()) {
            LoanApplicationRecord rejectedRecord = new LoanApplicationRecord(
                    applicationId,
                    ApplicationStatus.REJECTED,
                    null,
                    context,
                    PricingService.BASE_RATE,
                    context.tenureMonths(),
                    baseEmi,
                    baseTotalPayable,
                    baseBreakdown,
                    eligibilityResult.ruleEvaluations(),
                    eligibilityResult.rejectionReasons(),
                    createdAt
            );
            repository.save(rejectedRecord);
            logDecision(rejectedRecord);
            return toRejectedResponse(rejectedRecord);
        }

        RiskBand riskBand = riskClassificationService.classify(context.creditScore());
        InterestRateBreakdown rateBreakdown = pricingService.calculateBreakdown(context, riskBand);
        BigDecimal finalEmi = computationService.calculateEmi(
                context.loanAmount(),
                rateBreakdown.finalRate(),
                context.tenureMonths()
        );
        BigDecimal totalPayable = computationService.calculateTotalPayable(finalEmi, context.tenureMonths());

        RuleEvaluationResult offerEvaluation = offerValidationService.validate(context, finalEmi);
        List<RuleEvaluationResult> allEvaluations = new ArrayList<>(eligibilityResult.ruleEvaluations());
        allEvaluations.add(offerEvaluation);

        if (!offerEvaluation.passed()) {
            LoanApplicationRecord rejectedOfferRecord = new LoanApplicationRecord(
                    applicationId,
                    ApplicationStatus.REJECTED,
                    null,
                    context,
                    rateBreakdown.finalRate(),
                    context.tenureMonths(),
                    finalEmi,
                    totalPayable,
                    rateBreakdown,
                    allEvaluations,
                    List.of(offerEvaluation.rejectionReason()),
                    createdAt
            );
            repository.save(rejectedOfferRecord);
            logDecision(rejectedOfferRecord);
            return toRejectedResponse(rejectedOfferRecord);
        }

        LoanApplicationRecord approvedRecord = new LoanApplicationRecord(
                applicationId,
                ApplicationStatus.APPROVED,
                riskBand,
                context,
                rateBreakdown.finalRate(),
                context.tenureMonths(),
                finalEmi,
                totalPayable,
                rateBreakdown,
                allEvaluations,
                List.of(),
                createdAt
        );
        repository.save(approvedRecord);
        logDecision(approvedRecord);
        return toApprovedResponse(approvedRecord);
    }

    private ApplicationResponse toApprovedResponse(LoanApplicationRecord record) {
        OfferDto offer = new OfferDto(
                record.interestRate(),
                record.tenureMonths(),
                record.emi(),
                record.totalPayable()
        );
        return new ApplicationResponse(
                record.applicationId(),
                record.status(),
                record.riskBand(),
                offer,
                null
        );
    }

    private ApplicationResponse toRejectedResponse(LoanApplicationRecord record) {
        List<String> reasons = record.rejectionReasons().stream()
                .map(Enum::name)
                .toList();
        return new ApplicationResponse(
                record.applicationId(),
                record.status(),
                null,
                null,
                reasons
        );
    }

    private void logDecision(LoanApplicationRecord record) {
        log.info(
                "applicationId={}, status={}, riskBand={}, interestRate={}, emi={}, reasonsCount={}",
                record.applicationId(),
                record.status(),
                record.riskBand(),
                record.interestRate(),
                record.emi(),
                record.rejectionReasons().size()
        );
    }
}
