# LIPAS Business Workflows

1. **Customer Onboarding (`BRANCH_CLERK`, `AGENT_DESK`, `SERVICING_OFFICER`)**
   - Search existing customers before creation.
   - Registration runs duplicate detection on `(UPPER(FULL_NAME), DATE_OF_BIRTH)` and `(PHONE_PRIMARY, DATE_OF_BIRTH)`. Potential matches halt registration unless authorized staff explicitly confirms duplicate override.
   - Edits require a mandatory `changeReason` and write to `BL_AUDIT_LOG`.

2. **Proposal & Underwriting (`BRANCH_CLERK`/`AGENT_DESK` -> `UNDERWRITER`)**
   - Lifecycle: `DRAFT` -> `SUBMITTED` -> `UNDER_REVIEW` / `ADDITIONAL_INFO_REQUIRED` -> `READY_FOR_ISSUE` (or `DECLINED`).
   - Submission requires Life Assured, Health Declaration, Nominee/Appointee, and all mandatory checklist documents verified.
   - Declined proposals cannot be issued (`PolicyIssuanceService` enforces `READY_FOR_ISSUE`).

3. **Policy Issuance & Premium Collection**
   - Snapshots tariff rate version and rate per 1,000 SA onto `BL_POLICY`.
   - Generates full `BL_PREMIUM_SCHEDULE` over PPT using anchor-day month clamping.
   - Collections lock `BL_POLICY` and open `BL_PREMIUM_SCHEDULE` rows via `FOR UPDATE`, enforce `IDEMPOTENCY_KEY` and Struts Synchronizer Token, allocate oldest due installment first, and generate unique `RCPT...` + `TXN...`.
   - Posted receipts are immutable; authorized reversals insert `BL_PREMIUM_REVERSAL` and restore installment balances.

4. **Lapse, Revival, Benefits & Death Claims**
   - `LAPSE_BATCH` transitions overdue policies through `GRACE_PERIOD` -> `LAPSED` based on product frequency grace days.
   - Revival calculates pro-rata interest on overdue installments, requires health declaration + `BRANCH_MANAGER`/`UNDERWRITER` approval, and restores policy to `IN_FORCE` upon collection.
   - Bonus allocation, Surrender, Maturity, and Death Claim workflows each enforce verification, Branch Manager approval, atomic settlement transactions, and printable discharge/settlement vouchers.
