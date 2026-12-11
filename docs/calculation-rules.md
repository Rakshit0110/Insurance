# LIPAS Calculation Rules & Central Rounding Policy

## Central Rounding Policy (`MoneyUtil`)
- All currency arithmetic uses `java.math.BigDecimal` (no `double` or `float`).
- Final currency amounts: scale `2`, `RoundingMode.HALF_UP`.
- Tariff rates & surrender factors: scale `4`, `RoundingMode.HALF_UP`.
- Display format: Indian grouping (`Rs. 10,00,000.00`) and dates in `dd-MMM-yyyy`.

## 1. Illustrative Premium Formula (`PremiumCalculationService`)
- `AnnualBasePremium = (SumAssured / 1000) * RatePerThousand`
- `ModalBasePremium = AnnualBasePremium * ModalFactor` (`ANNUAL=1.0`, `HALF_YEARLY=0.51`, `QUARTERLY=0.26`, `MONTHLY=0.0875`)
- `LoadingAmount = ModalBasePremium * (UnderwritingLoadingPct / 100)`
- `TaxAmount = (ModalBasePremium + LoadingAmount) * (ProductTaxLevyPct / 100)`
- `TotalModalPremium = ModalBasePremium + LoadingAmount + TaxAmount`

## 2. Reversionary Bonus (`BenefitCalculationService`)
- `AnnualBonus = (SumAssured / 1000) * DeclaredBonusRatePerThousand`
- Stored per `(POLICY_ID, FINANCIAL_YEAR)` in `BL_POLICY_BONUS` (idempotent).

## 3. Surrender Value (`BenefitCalculationService`)
- Eligibility: policy `IN_FORCE` or `PAID_UP`, completed duration `>= SURRENDER_MIN_YEARS` (default 3 years).
- `GuaranteedSurrenderValue = EligiblePremiumsPaid * GSVFactor` (0.30 for 3–5 yrs, 0.50 for 6–10 yrs, 0.65 for 11+ yrs)
- `BonusSurrenderValue = VestedBonus * BSVFactor` (default 0.40)
- `NetSurrenderValue = max(0, GSV + BSV - OutstandingDeductions)`

## 4. Maturity Benefit
- `GrossMaturityBenefit = SumAssured + AccumulatedVestedBonus + ConfiguredTerminalBonus`
- `NetMaturityBenefit = max(0, GrossMaturityBenefit - OutstandingLoan - Deductions)`

## 5. Death Claim Provisional Benefit (`DEATH_ENDOW_V1`)
- `BaseCover = max(SumAssured, DEATH_PREMIUM_MULTIPLE * AnnualizedPremium)`
- `ProvisionalBenefit = max(0, BaseCover + AccumulatedVestedBonus - Deductions)`

## 6. Policy Revival Interest (`ServicingAndRevivalService`)
- Per overdue installment: `Interest = BalanceDue * (AnnualInterestPct / 100) * (OverdueDays / 365)`
- `TotalRevivalDue = Sum(OverdueInstallmentBalances) + Sum(InstallmentInterest)`
