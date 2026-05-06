# DEVELOPMENT_NOTES

## Overall approach

Built a Spring Boot REST service with layered architecture and a deterministic decision-engine flow:

- `controller`: HTTP endpoint and request/response orchestration
- `service`: orchestration, eligibility evaluation, risk, pricing, and offer checks
- `domain`: immutable context, pricing breakdown, rule results, and audit record
- `repository`: in-memory persistence for audit trail

The system is designed as a deterministic decision engine where every output can be fully explained and reproduced from persisted data.
Determinism was treated as a primary design constraint to ensure consistent outputs, testability, and auditability.

## Key design decisions

- Used immutable Java records for DTOs and audit record payload.
- Isolated EMI and total payable calculations in `LoanComputationService`.
- Introduced `LoanContext` to avoid parameter sprawl and keep business inputs explicit.
- Implemented rule-based eligibility with deterministic ordering to produce stable rejection output.
- Kept rejection reason response order identical to rule evaluation order for deterministic API behavior.
- Implemented centralized pricing with additive components (base + risk + employment + loan-size premium).
- Added explainability snapshots with rule evaluation results and rate breakdown.
- Implemented global error handling with structured error codes for clear `400` responses.
- Used `BigDecimal` with high-precision intermediate operations; EMI monthly rate is derived as `annualRate / 12 / 100`, and outputs are rounded to scale `2`.
- Added privacy-safe structured logging using `applicationId`, decision status, `interestRate`, and `emi` while excluding `name`, `monthlyIncome`, and `creditScore`.
- Refactoring was performed after achieving a working implementation to improve separation of concerns, extensibility, and deterministic behavior.

## Trade-offs considered

- Kept rules and pricing hardcoded for take-home clarity and low implementation risk.
- Avoided introducing external rule engines and distributed patterns to prevent over-engineering.
- Deliberately avoided introducing additional frameworks or distributed components to keep the solution focused, correct, and easy to reason about within assignment scope.
- Used in-memory repository instead of a database to keep scope focused on decision logic and contract accuracy.
- Kept a single endpoint as requested and did not add read/list APIs to avoid unnecessary surface area.
- Used `201` because a decision record is created; `200` would also be valid if modeled as pure computation.

## Assumptions made

- Rejected responses always return `riskBand: null`, matching provided sample format.
- Eligibility 60% EMI check uses base annual rate of 12%.
- Offer-level 50% EMI check uses the final computed interest rate (base + premiums).
- Business rejection remains `201` with `REJECTED` status; only malformed/invalid requests return `400`.

## Improvements with more time

- Add idempotency key/request hash support to handle duplicate submissions safely.
- Add rule-set versioning to bind each decision to effective policy version.
- Add persistence with PostgreSQL and JPA entities.
- Add integration tests with `MockMvc` for full HTTP contract verification.
- Add metrics and tracing for operational dashboards and alerting.
- Add encryption/tokenization strategy for sensitive applicant data.
- Add OpenAPI/Swagger docs.

## Refactoring evidence

The implementation was intentionally evolved in incremental steps instead of being built as a single bulk change:

- Started with a single orchestration service for end-to-end correctness, then extracted focused services for `risk`, `pricing`, and `offer` validation.
- Replaced inline eligibility checks with an ordered `EligibilityRule` strategy and `EligibilityEngine` to improve extensibility and deterministic behavior.
- Introduced `LoanContext` after the initial implementation to remove parameter sprawl and make business inputs explicit.
- Expanded audit persistence from basic decision output to full explainability snapshot (`context`, `ruleEvaluations`, `rateBreakdown`, computed financial values).
- Standardized error contracts by adding explicit error codes to improve API consistency and reviewer clarity.
- Refactoring steps were kept incremental and reviewable, ensuring each change preserved behavior while improving structure.
- These changes are reflected as separate incremental commits to clearly demonstrate evolution from initial implementation to a more modular and extensible design.

These changes reflect natural iteration and restructuring while preserving behavior and improving testability, readability, and future extensibility.
