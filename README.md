# Loan Underwriting Decision Engine

A deterministic, explainable, and audit-ready decision engine built using Spring Boot that evaluates loan applications, applies underwriting rules, and generates a single tenure-based offer.

The system is designed as a decision engine (not CRUD), where every outcome is reproducible, traceable, and consistent.
The system prioritizes correctness, determinism, and auditability over premature optimization.

## Reviewer Quick Guide

If you have 3 minutes, read in this order:

1. `API` for contract and status semantics
2. `Decision Flow` for end-to-end behavior
3. `High-Level Design (HLD)` diagram for architecture
4. `Low-Level Design (LLD)` diagram for rule and computation pipeline
5. `System Guarantees` for determinism, explainability, and replayability
6. `Trade-offs` and `Future Improvements` for engineering judgment

## Tech Stack

- Java 21
- Spring Boot
- Maven
- JUnit 5

## Run Locally

```bash
mvn spring-boot:run
```

## API

### `POST /applications`

- Returns `201 Created` when a decision record is generated (chosen approach)
- `200 OK` is also valid if the endpoint is modeled as pure computation
- Returns `400 Bad Request` for validation or malformed input
- `REJECTED` is a business outcome, not an HTTP error response
- Endpoint behavior is deterministic (same input yields same output); idempotency keys are not implemented in this scope

## Swagger / OpenAPI

After starting the app, use:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Decision Flow

1. Validate request input
2. Build internal `LoanContext`
3. Evaluate eligibility rules (collect all failures)
4. If rejected, persist decision and return
5. Classify risk band
6. Calculate final interest rate (base + premiums)
7. Compute EMI and total payable
8. Validate offer (`EMI <= 50%` of monthly income)
9. Persist final decision snapshot
10. Return response

## Sample Request

```json
{
  "applicant": {
    "name": "John Doe",
    "age": 30,
    "monthlyIncome": 75000,
    "employmentType": "SALARIED",
    "creditScore": 720
  },
  "loan": {
    "amount": 500000,
    "tenureMonths": 36,
    "purpose": "PERSONAL"
  }
}
```

## Sample Response (APPROVED)

```json
{
  "applicationId": "f7fd5896-c493-4c72-aa98-fec26a4bd0ef",
  "status": "APPROVED",
  "riskBand": "MEDIUM",
  "offer": {
    "interestRate": 13.5,
    "tenureMonths": 36,
    "emi": 16880.02,
    "totalPayable": 607680.72
  }
}
```

## Sample Response (REJECTED)

```json
{
  "applicationId": "97cf25fa-fbd5-44fa-a8ba-5e7dabf419f6",
  "status": "REJECTED",
  "riskBand": null,
  "rejectionReasons": [
    "EMI_EXCEEDS_60_PERCENT"
  ]
}
```

## High-Level Design (HLD)

- Layered architecture: Controller -> Application Service -> Domain -> Repository
- Rule-based eligibility engine using `EligibilityRule`
- Stateless request processing
- Audit-first design with replayable decision snapshots
- End-to-end orchestration is captured in the `Decision Flow` section above

```mermaid
flowchart TD
    Client[Client] --> Controller[LoanApplicationController]
    Controller --> AppService["LoanDecisionService (Orchestrator)"]
    AppService --> EligibilityEngine[EligibilityEngine]
    AppService --> RiskService[RiskClassificationService]
    AppService --> PricingService[PricingService]
    AppService --> ComputationService[LoanComputationService]
    AppService --> OfferService[OfferValidationService]
    AppService --> Repository[LoanApplicationRepository]
    Repository --> AuditStore[DecisionSnapshotStore]
    AppService --> Response[ApplicationResponse]
    Response --> Client
```

## Decision Engine Highlights

- The system is designed as a deterministic decision engine where every output can be fully explained and reproduced from persisted data
- Deterministic financial calculations using `BigDecimal` and `HALF_UP` rounding
- Rule-based eligibility engine with deterministic rule ordering
- Eligibility evaluation (`EMI > 60%`) is explicitly separated from offer validation (`EMI > 50%`) to keep decision boundaries clear
- Rejection reasons are emitted in the same order as rule evaluation for stable API responses
- Explainable and replayable decision snapshots in audit persistence
- Structured logs include `applicationId`, decision status, and derived values (`interestRate`, `emi`)
- Sensitive fields (`name`, `monthlyIncome`, `creditScore`) are masked or excluded

## System Guarantees

- Same input always produces identical decision, pricing, and EMI values (determinism)
- Every decision is fully explainable via persisted rule evaluations and derived values
- No partial decisions are persisted; each snapshot is complete and replayable
- Rejection reasons are exhaustive and returned in deterministic order
- Computation is independent of system time or external state

## Low-Level Design (LLD)

This section captures core rule logic, financial computation details, and module-level structure.

```mermaid
flowchart TD
    Start[StartRequest] --> BuildContext[BuildLoanContext]
    BuildContext --> CalcBaseEmi[CalculateBaseEmiAt12]
    CalcBaseEmi --> Rule1[CreditScoreRule]
    Rule1 --> Rule2[AgeTenureRule]
    Rule2 --> Rule3[Emi60PercentRule]
    Rule3 --> HasEligibilityFailure{"AnyEligibilityFailure?"}
    HasEligibilityFailure -->|Yes| PersistEligibilityReject[PersistRejectedSnapshot]
    PersistEligibilityReject --> ReturnEligibilityReject[ReturnRejectedResponse]
    HasEligibilityFailure -->|No| ClassifyRisk[ClassifyRiskBand]
    ClassifyRisk --> ComputeRate[ComputeInterestRateBreakdown]
    ComputeRate --> ComputeOfferEmi[ComputeFinalEmiAndTotal]
    ComputeOfferEmi --> OfferCheck{"OfferRuleEmiGreaterThan50?"}
    OfferCheck -->|Yes| PersistOfferReject[PersistRejectedSnapshot]
    PersistOfferReject --> ReturnOfferReject[ReturnRejectedResponse]
    OfferCheck -->|No| PersistApproved[PersistApprovedSnapshot]
    PersistApproved --> ReturnApproved[ReturnApprovedResponse]
```

## Ordered Eligibility Rules

1. `CreditScoreRule`: reject when `creditScore < 600`
2. `AgeTenureRule`: reject when `age + tenureYears > 65`
3. `Emi60PercentRule`: reject when `baseEmi > 60% of monthlyIncome`

## Financial Computation Notes

- EMI monthly rate is derived as `annualRate / 12 / 100`
- Monthly rate formula: `r = annualRate / 12 / 100`
- High precision is used for intermediate math; outputs are rounded to scale `2` with `HALF_UP`
- Intermediate computations use higher precision before final rounding to avoid cumulative rounding errors

## Trade-offs

- Rules and pricing logic are hardcoded for assignment clarity and simplicity
- In-memory persistence is used for assignment scope and easy local setup
- Full external rule-engine integration was intentionally avoided to keep solution focused

## Future Improvements

- External rule engine or config-driven policy management
- Idempotency key support for duplicate request handling
- Rule versioning for historical consistency and replay
- Credit bureau integration for richer risk signals
- Relational database persistence for long-term audit trail
- Metrics and tracing for production observability

## Project Structure

- `controller/`: REST endpoints
- `service/`: orchestration and domain services
- `service/eligibility/`: ordered rule engine and rule implementations
- `domain/`: core business models and enums
- `repository/`: persistence contracts and implementations
- `dto/`: request and response contracts
- `exception/`: global error handling

## Tests

```bash
mvn test
```
